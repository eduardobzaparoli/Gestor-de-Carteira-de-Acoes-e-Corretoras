package com.bominvestidor.spring.service.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bominvestidor.spring.domain.user.User;
import com.bominvestidor.spring.domain.user.UserRole;
import com.bominvestidor.spring.domain.user.UserStatus;
import com.bominvestidor.spring.dto.auth.AuthenticationResponse;
import com.bominvestidor.spring.dto.auth.LoginRequest;
import com.bominvestidor.spring.dto.auth.RegisterRequest;
import com.bominvestidor.spring.dto.auth.UpdateProfileRequest;
import com.bominvestidor.spring.dto.user.PublicUserResponse;
import com.bominvestidor.spring.entity.user.UserEntity;
import com.bominvestidor.spring.exception.AuthenticatedUserNotFoundException;
import com.bominvestidor.spring.exception.AccountInactiveException;
import com.bominvestidor.spring.exception.DuplicateEmailException;
import com.bominvestidor.spring.exception.InvalidCredentialsException;
import com.bominvestidor.spring.exception.InvalidUserDataException;
import com.bominvestidor.spring.exception.LoginTemporarilyLockedException;
import com.bominvestidor.spring.mapper.user.UserMapper;
import com.bominvestidor.spring.repository.user.UserRepository;
import com.bominvestidor.spring.security.IssuedToken;
import com.bominvestidor.spring.security.JwtTokenService;
import com.bominvestidor.spring.service.user.UserDataNormalizer;

@Service
public class AuthService {

	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
	private static final String EMAIL_UNIQUE_CONSTRAINT = "uk_users_email";
	private static final int MAX_FAILED_LOGIN_ATTEMPTS = 5;
	private static final Duration LOGIN_LOCK_DURATION = Duration.ofMinutes(15);

	private final UserRepository userRepository;
	private final UserMapper userMapper;
	private final UserDataNormalizer normalizer;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenService jwtTokenService;
	private final Clock clock;

	public AuthService(UserRepository userRepository, UserMapper userMapper, UserDataNormalizer normalizer,
			PasswordEncoder passwordEncoder, JwtTokenService jwtTokenService, Clock clock) {
		this.userRepository = userRepository;
		this.userMapper = userMapper;
		this.normalizer = normalizer;
		this.passwordEncoder = passwordEncoder;
		this.jwtTokenService = jwtTokenService;
		this.clock = clock;
	}

	@Transactional
	public PublicUserResponse register(RegisterRequest request) {
		String name = normalizer.normalizeName(request.name());
		String email = normalizer.normalizeEmail(request.email());
		validateRegistration(name, email, request.password());

		if (userRepository.existsByEmail(email)) {
			throw new DuplicateEmailException();
		}

		Instant now = clock.instant();
		User user = new User(
				UUID.randomUUID(),
				name,
				email,
				passwordEncoder.encode(request.password()),
				UserRole.INVESTOR,
				UserStatus.ACTIVE,
				now,
				now);

		try {
			UserEntity saved = userRepository.saveAndFlush(userMapper.toEntity(user));
			return userMapper.toPublicResponse(userMapper.toDomain(saved));
		}
		catch (DataIntegrityViolationException exception) {
			if (isEmailUniqueConstraint(exception)) {
				throw new DuplicateEmailException();
			}
			throw exception;
		}
	}

	@Transactional(noRollbackFor = { InvalidCredentialsException.class, LoginTemporarilyLockedException.class })
	public AuthenticationResponse login(LoginRequest request) {
		String email = normalizer.normalizeEmail(request.email());
		UserEntity entity = userRepository.findByEmailForUpdate(email).orElseThrow(InvalidCredentialsException::new);
		Instant now = clock.instant();
		Instant lockedUntil = entity.getLoginLockedUntil();
		if (lockedUntil != null && now.isBefore(lockedUntil)) {
			throw new LoginTemporarilyLockedException();
		}
		if (!passwordEncoder.matches(request.password(), entity.getPasswordHash())) {
			int previousAttempts = lockedUntil == null ? entity.getFailedLoginAttempts() : 0;
			int failedAttempts = previousAttempts + 1;
			Instant newLock = failedAttempts >= MAX_FAILED_LOGIN_ATTEMPTS ? now.plus(LOGIN_LOCK_DURATION) : null;
			entity.recordLoginFailure(failedAttempts, newLock);
			userRepository.saveAndFlush(entity);
			if (newLock != null) {
				throw new LoginTemporarilyLockedException();
			}
			throw new InvalidCredentialsException();
		}
		User user = userMapper.toDomain(entity);
		if (user.status() == UserStatus.INACTIVE) {
			throw new AccountInactiveException();
		}
		if (entity.getFailedLoginAttempts() > 0 || lockedUntil != null) {
			entity.clearLoginFailures();
			userRepository.saveAndFlush(entity);
		}
		IssuedToken issuedToken = jwtTokenService.issue(user);

		return new AuthenticationResponse(
				issuedToken.value(),
				"Bearer",
				issuedToken.expiresAt(),
				userMapper.toPublicResponse(user));
	}

	@Transactional(readOnly = true)
	public PublicUserResponse currentUser(String subject) {
		return userRepository.findById(authenticatedUserId(subject))
				.map(userMapper::toDomain)
				.map(userMapper::toPublicResponse)
				.orElseThrow(AuthenticatedUserNotFoundException::new);
	}

	@Transactional
	public PublicUserResponse updateCurrentUser(String subject, UpdateProfileRequest request) {
		UUID userId = authenticatedUserId(subject);
		UserEntity user = userRepository.findById(userId)
				.orElseThrow(AuthenticatedUserNotFoundException::new);
		String name = normalizer.normalizeName(request.name());
		String email = normalizer.normalizeEmail(request.email());
		validateIdentity(name, email);

		if (!user.getEmail().equals(email) && userRepository.existsByEmailAndIdNot(email, userId)) {
			throw new DuplicateEmailException();
		}

		String passwordHash = updatedPasswordHash(user, request.currentPassword(), request.newPassword());
		user.updateProfile(name, email, passwordHash);
		try {
			UserEntity saved = userRepository.saveAndFlush(user);
			return userMapper.toPublicResponse(userMapper.toDomain(saved));
		}
		catch (DataIntegrityViolationException exception) {
			if (isEmailUniqueConstraint(exception)) {
				throw new DuplicateEmailException();
			}
			throw exception;
		}
	}

	private void validateRegistration(String name, String email, String password) {
		validateIdentity(name, email);
		validatePassword("password", password);
	}

	private void validateIdentity(String name, String email) {
		if (name == null || name.isBlank()) {
			throw new InvalidUserDataException("name", "Name is required");
		}
		if (name.length() > 100) {
			throw new InvalidUserDataException("name", "Name must have at most 100 characters");
		}
		if (email == null || email.isBlank()) {
			throw new InvalidUserDataException("email", "Email is required");
		}
		if (email.length() > 254 || !EMAIL_PATTERN.matcher(email).matches()) {
			throw new InvalidUserDataException("email", "Email must be valid and have at most 254 characters");
		}
	}

	private void validatePassword(String field, String password) {
		if (password == null || password.length() < 8 || password.length() > 72) {
			throw new InvalidUserDataException(field, "Password must have between 8 and 72 characters");
		}
	}

	private String updatedPasswordHash(UserEntity user, String currentPassword, String newPassword) {
		if (newPassword == null) {
			return user.getPasswordHash();
		}
		validatePassword("newPassword", newPassword);
		if (currentPassword == null || currentPassword.isBlank()
				|| !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
			throw new InvalidUserDataException("currentPassword", "Current password is invalid");
		}
		if (passwordEncoder.matches(newPassword, user.getPasswordHash())) {
			throw new InvalidUserDataException("newPassword", "New password must be different from current password");
		}
		return passwordEncoder.encode(newPassword);
	}

	private UUID authenticatedUserId(String subject) {
		try {
			return UUID.fromString(subject);
		}
		catch (IllegalArgumentException | NullPointerException exception) {
			throw new AuthenticatedUserNotFoundException();
		}
	}

	private boolean isEmailUniqueConstraint(Throwable throwable) {
		Throwable current = throwable;
		while (current != null) {
			if (current instanceof ConstraintViolationException constraintViolation) {
				String constraintName = constraintViolation.getConstraintName();
				if (constraintName != null
						&& constraintName.toLowerCase(Locale.ROOT).contains(EMAIL_UNIQUE_CONSTRAINT)) {
					return true;
				}
			}
			String message = current.getMessage();
			if (message != null && message.toLowerCase(Locale.ROOT).contains(EMAIL_UNIQUE_CONSTRAINT)) {
				return true;
			}
			current = current.getCause();
		}
		return false;
	}
}
