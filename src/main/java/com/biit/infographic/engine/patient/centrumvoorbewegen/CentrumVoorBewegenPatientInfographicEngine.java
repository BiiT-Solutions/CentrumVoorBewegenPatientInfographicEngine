package com.biit.infographic.engine.patient.centrumvoorbewegen;

import java.io.File;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.biit.bean.loader.HotBean;
import com.biit.infographic.engine.IInfographicEngine;
import com.biit.infographic.engine.InfographicEngine;
import com.biit.infographic.engine.datasource.IEngineDataSource;
import com.biit.infographic.engine.exceptions.ElementDoesNotExistsException;
import com.biit.infographic.engine.exceptions.InvalidParameterException;
import com.biit.infographic.engine.exceptions.ReportNotReady;
import com.biit.infographic.engine.types.IInfographicEngineContext;
import com.biit.infographic.engine.types.IParameter;
import com.biit.infographic.engine.types.IPatientInfographicEngine;
import com.biit.infographic.engine.types.InfographicDefinition;

@HotBean(priority=1)
@Component
public class CentrumVoorBewegenPatientInfographicEngine extends InfographicEngine implements IPatientInfographicEngine {

	public static final String COMPANY_FOLDER_PATH = "CentrumVoorBewegenPatient" + File.separator;
	public static final String DISPLAY_NAME = "CentrumVoorBewegen Patient Infographic";

	@Autowired
	@Qualifier("centrumvoorbewegen")
	private IEngineDataSource patientEngineDataSource;

	@Override
	public Map<InfographicDefinition, Set<IParameter>> getValues(Map<InfographicDefinition, Set<IParameter>> parameters, IInfographicEngineContext context)
			throws InvalidParameterException, ElementDoesNotExistsException, ReportNotReady {
		return patientEngineDataSource.getValues(parameters, context);
	}

	@Override
	public String getReportPath() {
		return super.getReportPath() + COMPANY_FOLDER_PATH;
	}

	@Override
	public String getDisplayName() {
		return DISPLAY_NAME;
	}

	@Override
	public Class<? extends IInfographicEngine> getClassWithResources() {
		return CentrumVoorBewegenPatientInfographicEngine.class;
	}
}
