package com.biit.infographic.engine.patient.centrumvoorbewegen.mock;

import java.util.HashSet;
import java.util.Set;

import com.biit.infographic.engine.patient.centrumvoorbewegen.definitions.ParameterName;
import com.biit.infographic.engine.patient.centrumvoorbewegen.definitions.ParameterType;
import com.biit.infographic.engine.types.Parameter;

public class CentrumVoorBewegenParameterFactory {
	private final Set<Parameter> parameters;
	private static CentrumVoorBewegenParameterFactory instance;

	private CentrumVoorBewegenParameterFactory() {
		parameters = new HashSet<>();
		parameters.add(createParameter(ParameterName.TITLE, ParameterType.DROOLS, "text", "color"));
		parameters.add(createParameter(ParameterName.FMS, ParameterType.DROOLS, "Value", "Image"));
		parameters.add(createParameter(ParameterName.FMS_GOAL, ParameterType.GOAL, "Score", "Value"));
		parameters.add(createParameter(ParameterName.CONCLUSION, ParameterType.TEXT, ParameterName.CONCLUSION.name()));
	}

	public static CentrumVoorBewegenParameterFactory getInstance() {
		if (instance == null) {
			synchronized (CentrumVoorBewegenParameterFactory.class) {
				if (instance == null) {
					instance = new CentrumVoorBewegenParameterFactory();
				}
			}
		}
		return instance;
	}

	private Parameter createParameter(ParameterName name, ParameterType type, String... attributes) {
		Parameter parameter = new Parameter();
		parameter.setName(name.name());
		parameter.setType(type.name());
		for (String attribute : attributes) {
			parameter.getAttributes().put(attribute, "");
		}
		return parameter;
	}

	public Parameter getParameter(ParameterName parameterName) {
		for (Parameter parameter : parameters) {
			if (parameter.getName().equalsIgnoreCase(parameterName.name())) {
				return parameter;
			}
		}
		return null;
	}
}
