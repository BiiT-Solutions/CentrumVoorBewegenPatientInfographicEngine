package com.biit.infographic.engine.patient.centrumvoorbewegen.exceptions;

import com.biit.infographic.engine.exceptions.ElementDoesNotExistsException;


public class DroolsResponseFailedException extends ElementDoesNotExistsException {
	private static final long serialVersionUID = -6437180888208042303L;

	public DroolsResponseFailedException(String message) {
		super(message);
	}
}
