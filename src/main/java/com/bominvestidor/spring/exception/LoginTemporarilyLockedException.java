package com.bominvestidor.spring.exception;

public class LoginTemporarilyLockedException extends RuntimeException {

	public LoginTemporarilyLockedException() {
		super("Too many login attempts. Try again later");
	}
}
