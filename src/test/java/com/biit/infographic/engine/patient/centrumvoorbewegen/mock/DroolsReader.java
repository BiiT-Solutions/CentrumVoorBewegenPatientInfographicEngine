package com.biit.infographic.engine.patient.centrumvoorbewegen.mock;

import java.io.FileNotFoundException;
import java.nio.charset.Charset;

import com.biit.form.result.FormResult;
import com.biit.utils.file.FileReader;

public class DroolsReader implements com.biit.usmo.core.drools.IDroolsReader {
	private final static String RESOURCE = "FMS_DroolsResult.xml";

	@Override
	public void clearCache(FormResult formResult, String patientId) {
	}

	@Override
	public String getResultsFromDrools(FormResult formResult, String patientId) {
		try {
			return FileReader.getResource(RESOURCE, Charset.defaultCharset());
		} catch (FileNotFoundException e) {
		}
		return null;
	}

	@Override
	public void evictAllCache() {
		// TODO Auto-generated method stub

	}

}
