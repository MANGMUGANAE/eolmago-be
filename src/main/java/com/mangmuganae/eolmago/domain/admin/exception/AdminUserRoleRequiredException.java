package com.mangmuganae.eolmago.domain.admin.exception;

import com.mangmuganae.eolmago.global.exception.CustomException;
import com.mangmuganae.eolmago.global.exception.ErrorCode;

public class AdminUserRoleRequiredException extends CustomException {

  public AdminUserRoleRequiredException(ErrorCode errorCode) {
    super(errorCode);
  }
}
