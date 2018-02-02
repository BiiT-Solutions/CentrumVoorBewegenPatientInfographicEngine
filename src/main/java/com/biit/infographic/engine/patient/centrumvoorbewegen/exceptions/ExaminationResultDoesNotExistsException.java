package com.biit.infographic.engine.patient.centrumvoorbewegen.exceptions;

import com.biit.infographic.engine.exceptions.ElementDoesNotExistsException;


public class ExaminationResultDoesNotExistsException extends ElementDoesNotExistsException {
	private static final long serialVersionUID = 1467930746103223230L;

	public ExaminationResultDoesNotExistsException(String message) {
		super(message);
	}
}
