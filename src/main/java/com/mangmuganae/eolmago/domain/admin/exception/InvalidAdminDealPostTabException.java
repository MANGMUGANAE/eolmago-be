package com.mangmuganae.eolmago.domain.admin.exception;

import com.mangmuganae.eolmago.global.exception.CustomException;
import com.mangmuganae.eolmago.global.exception.ErrorCode;

public class InvalidAdminDealPostTabException extends CustomException {

  public InvalidAdminDealPostTabException(ErrorCode errorCode) {
    super(errorCode);
  }
}
