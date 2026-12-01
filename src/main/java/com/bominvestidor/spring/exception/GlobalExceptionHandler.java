package com.bominvestidor.spring.exception;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import com.bominvestidor.spring.dto.error.ApiErrorResponse;
import com.bominvestidor.spring.dto.error.FieldErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException exception,
			HttpServletRequest request) {
		List<FieldErrorResponse> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
				.map(error -> new FieldErrorResponse(error.getField(), error.getDefaultMessage()))
				.sorted(Comparator.comparing(FieldErrorResponse::field))
				.toList();
		return response(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed",
				request.getRequestURI(), fieldErrors);
	}

	@ExceptionHandler(InvalidUserDataException.class)
	ResponseEntity<ApiErrorResponse> handleInvalidUserData(InvalidUserDataException exception,
			HttpServletRequest request) {
		return response(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed",
				request.getRequestURI(), List.of(new FieldErrorResponse(exception.getField(), exception.getMessage())));
	}

	@ExceptionHandler(InvalidBrokerageDataException.class)
	ResponseEntity<ApiErrorResponse> handleInvalidBrokerageData(InvalidBrokerageDataException exception,
			HttpServletRequest request) {
		return response(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed",
				request.getRequestURI(), exception.getFieldErrors());
	}

	@ExceptionHandler(InvalidPortfolioDataException.class)
	ResponseEntity<ApiErrorResponse> handleInvalidPortfolioData(InvalidPortfolioDataException exception,
			HttpServletRequest request) {
		return response(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed",
				request.getRequestURI(), exception.getFieldErrors());
	}

	@ExceptionHandler(InvalidAssetSearchDataException.class)
	ResponseEntity<ApiErrorResponse> handleInvalidAssetSearchData(InvalidAssetSearchDataException exception,
			HttpServletRequest request) {
		return response(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed",
				request.getRequestURI(), exception.getFieldErrors());
	}

	@ExceptionHandler(InvalidIncomeEventDataException.class)
	ResponseEntity<ApiErrorResponse> handleInvalidIncomeEventData(InvalidIncomeEventDataException exception,
			HttpServletRequest request) {
		return response(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed",
				request.getRequestURI(), exception.getFieldErrors());
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ResponseEntity<ApiErrorResponse> handleUnreadableMessage(HttpMessageNotReadableException exception,
			HttpServletRequest request) {
		return response(HttpStatus.BAD_REQUEST, "MALFORMED_JSON", "Request body is invalid",
				request.getRequestURI(), List.of());
	}

	@ExceptionHandler(DuplicateEmailException.class)
	ResponseEntity<ApiErrorResponse> handleDuplicateEmail(DuplicateEmailException exception,
			HttpServletRequest request) {
		return response(HttpStatus.CONFLICT, "EMAIL_ALREADY_REGISTERED", exception.getMessage(),
				request.getRequestURI(), List.of());
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	ResponseEntity<ApiErrorResponse> handleMissingRequestParameter(MissingServletRequestParameterException exception,
			HttpServletRequest request) {
		return response(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed", request.getRequestURI(),
				List.of(new FieldErrorResponse(exception.getParameterName(), "Parameter is required")));
	}

	@ExceptionHandler(BrokerageConflictException.class)
	ResponseEntity<ApiErrorResponse> handleBrokerageConflict(BrokerageConflictException exception,
			HttpServletRequest request) {
		return response(HttpStatus.CONFLICT, exception.getCode(), exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(UserNotFoundException.class)
	ResponseEntity<ApiErrorResponse> handleUserNotFound(UserNotFoundException exception, HttpServletRequest request) {
		return response(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(AdminUserConflictException.class)
	ResponseEntity<ApiErrorResponse> handleAdminUserConflict(AdminUserConflictException exception,
			HttpServletRequest request) {
		return response(HttpStatus.CONFLICT, exception.getCode(), exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(AccountInactiveException.class)
	ResponseEntity<ApiErrorResponse> handleAccountInactive(AccountInactiveException exception,
			HttpServletRequest request) {
		return response(HttpStatus.UNAUTHORIZED, "ACCOUNT_INACTIVE", exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(PortfolioConflictException.class)
	ResponseEntity<ApiErrorResponse> handlePortfolioConflict(PortfolioConflictException exception,
			HttpServletRequest request) {
		return response(HttpStatus.CONFLICT, exception.getCode(), exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(PortfolioTransactionConflictException.class)
	ResponseEntity<ApiErrorResponse> handlePortfolioTransactionConflict(PortfolioTransactionConflictException exception,
			HttpServletRequest request) {
		return response(HttpStatus.CONFLICT, exception.getCode(), exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(RegisteredAssetConflictException.class)
	ResponseEntity<ApiErrorResponse> handleRegisteredAssetConflict(RegisteredAssetConflictException exception,
			HttpServletRequest request) {
		return response(HttpStatus.CONFLICT, exception.getCode(), exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(PortfolioIncomeEventConflictException.class)
	ResponseEntity<ApiErrorResponse> handlePortfolioIncomeEventConflict(PortfolioIncomeEventConflictException exception,
			HttpServletRequest request) {
		return response(HttpStatus.CONFLICT, exception.getCode(), exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(BrokerageNotFoundException.class)
	ResponseEntity<ApiErrorResponse> handleBrokerageNotFound(BrokerageNotFoundException exception,
			HttpServletRequest request) {
		return response(HttpStatus.NOT_FOUND, "BROKERAGE_NOT_FOUND", exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(RegisteredAssetNotFoundException.class)
	ResponseEntity<ApiErrorResponse> handleRegisteredAssetNotFound(RegisteredAssetNotFoundException exception,
			HttpServletRequest request) {
		return response(HttpStatus.NOT_FOUND, "REGISTERED_ASSET_NOT_FOUND", exception.getMessage(),
				request.getRequestURI(), List.of());
	}

	@ExceptionHandler(PortfolioNotFoundException.class)
	ResponseEntity<ApiErrorResponse> handlePortfolioNotFound(PortfolioNotFoundException exception,
			HttpServletRequest request) {
		return response(HttpStatus.NOT_FOUND, "PORTFOLIO_NOT_FOUND", exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(PortfolioTransactionNotFoundException.class)
	ResponseEntity<ApiErrorResponse> handlePortfolioTransactionNotFound(PortfolioTransactionNotFoundException exception,
			HttpServletRequest request) {
		return response(HttpStatus.NOT_FOUND, "TRANSACTION_NOT_FOUND", exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(PortfolioIncomeEventNotFoundException.class)
	ResponseEntity<ApiErrorResponse> handlePortfolioIncomeEventNotFound(PortfolioIncomeEventNotFoundException exception,
			HttpServletRequest request) {
		return response(HttpStatus.NOT_FOUND, "INCOME_EVENT_NOT_FOUND", exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(BrokerageRuleException.class)
	ResponseEntity<ApiErrorResponse> handleBrokerageRule(BrokerageRuleException exception,
			HttpServletRequest request) {
		return response(HttpStatus.UNPROCESSABLE_ENTITY, exception.getCode(), exception.getMessage(),
				request.getRequestURI(), List.of());
	}

	@ExceptionHandler(BrokerageProviderUnavailableException.class)
	ResponseEntity<ApiErrorResponse> handleBrokerageProviderUnavailable(BrokerageProviderUnavailableException exception,
			HttpServletRequest request) {
		return response(HttpStatus.SERVICE_UNAVAILABLE, exception.getCode(), exception.getMessage(),
				request.getRequestURI(), List.of());
	}

	@ExceptionHandler(AssetProviderUnavailableException.class)
	ResponseEntity<ApiErrorResponse> handleAssetProviderUnavailable(AssetProviderUnavailableException exception,
			HttpServletRequest request) {
		return response(HttpStatus.SERVICE_UNAVAILABLE, exception.getCode(), exception.getMessage(),
				request.getRequestURI(), List.of());
	}

	@ExceptionHandler(AssetQuoteUnavailableException.class)
	ResponseEntity<ApiErrorResponse> handleAssetQuoteUnavailable(AssetQuoteUnavailableException exception,
			HttpServletRequest request) {
		return response(HttpStatus.SERVICE_UNAVAILABLE, "ASSET_QUOTE_UNAVAILABLE", exception.getMessage(),
				request.getRequestURI(), List.of());
	}

	@ExceptionHandler(HistoricalPriceUnavailableException.class)
	ResponseEntity<ApiErrorResponse> handleHistoricalPriceUnavailable(HistoricalPriceUnavailableException exception,
			HttpServletRequest request) {
		return response(HttpStatus.SERVICE_UNAVAILABLE, "HISTORICAL_PRICE_UNAVAILABLE", exception.getMessage(),
				request.getRequestURI(), List.of());
	}

	@ExceptionHandler(ExchangeRateUnavailableException.class)
	ResponseEntity<ApiErrorResponse> handleExchangeRateUnavailable(ExchangeRateUnavailableException exception,
			HttpServletRequest request) {
		return response(HttpStatus.SERVICE_UNAVAILABLE, "EXCHANGE_RATE_UNAVAILABLE", exception.getMessage(),
				request.getRequestURI(), List.of());
	}

	@ExceptionHandler(CepNotFoundException.class)
	ResponseEntity<ApiErrorResponse> handleCepNotFound(CepNotFoundException exception, HttpServletRequest request) {
		return response(HttpStatus.NOT_FOUND, "CEP_NOT_FOUND", exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(AccessDeniedException.class)
	ResponseEntity<ApiErrorResponse> handleAccessDenied(AccessDeniedException exception, HttpServletRequest request) {
		return response(HttpStatus.FORBIDDEN, "FORBIDDEN", "You do not have permission to access this resource",
				request.getRequestURI(), List.of());
	}

	@ExceptionHandler({ InvalidCredentialsException.class, AuthenticatedUserNotFoundException.class })
	ResponseEntity<ApiErrorResponse> handleUnauthorized(RuntimeException exception, HttpServletRequest request) {
		String code = exception instanceof InvalidCredentialsException ? "INVALID_CREDENTIALS" : "UNAUTHORIZED";
		return response(HttpStatus.UNAUTHORIZED, code, exception.getMessage(), request.getRequestURI(), List.of());
	}

	@ExceptionHandler(LoginTemporarilyLockedException.class)
	ResponseEntity<ApiErrorResponse> handleLoginTemporarilyLocked(LoginTemporarilyLockedException exception,
			HttpServletRequest request) {
		return response(HttpStatus.TOO_MANY_REQUESTS, "LOGIN_TEMPORARILY_LOCKED", exception.getMessage(),
				request.getRequestURI(), List.of());
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<ApiErrorResponse> handleUnexpected(Exception exception, HttpServletRequest request) {
		LOGGER.error("Unexpected request failure", exception);
		return response(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "An unexpected error occurred",
				request.getRequestURI(), List.of());
	}

	private ResponseEntity<ApiErrorResponse> response(HttpStatus status, String code, String message, String path,
			List<FieldErrorResponse> fieldErrors) {
		ApiErrorResponse body = new ApiErrorResponse(Instant.now(), status.value(), code, message, path, fieldErrors);
		return ResponseEntity.status(status).body(body);
	}
}
