package com.biit.infographic.engine.patient.centrumvoorbewegen.exceptions;

import com.biit.infographic.engine.exceptions.ElementDoesNotExistsException;


public class ExaminationFormDoesNotExistsException extends ElementDoesNotExistsException {
	private static final long serialVersionUID = 7541901755099546642L;

	public ExaminationFormDoesNotExistsException(String message) {
		super(message);
	}
}
