package com.biit.infographic.engine.patient.centrumvoorbewegen;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.activiti.engine.impl.util.io.StringStreamSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import com.biit.bean.loader.HotBean;
import com.biit.form.entity.IQuestionWithAnswers;
import com.biit.form.entity.TreeObject;
import com.biit.infographic.engine.datasource.IEngineDataSource;
import com.biit.infographic.engine.exceptions.ElementDoesNotExistsException;
import com.biit.infographic.engine.exceptions.InvalidParameterException;
import com.biit.infographic.engine.patient.centrumvoorbewegen.definitions.AttributeType;
import com.biit.infographic.engine.patient.centrumvoorbewegen.definitions.ParameterType;
import com.biit.infographic.engine.patient.centrumvoorbewegen.exceptions.InvalidAppointmentException;
import com.biit.infographic.engine.types.IInfographicEngineContext;
import com.biit.infographic.engine.types.IParameter;
import com.biit.infographic.engine.types.InfographicDefinition;
import com.biit.usmo.core.drools.IDroolsReader;
import com.biit.usmo.logger.UsmoLogger;
import com.biit.usmo.persistence.dao.IExaminationFormDao;
import com.biit.usmo.persistence.dao.IExaminationResultDao;
import com.biit.usmo.persistence.entity.Appointment;
import com.biit.usmo.persistence.entity.AppointmentStatus;
import com.biit.usmo.persistence.entity.ExaminationForm;
import com.biit.usmo.persistence.entity.ExaminationResult;
import com.biit.usmo.persistence.entity.ReportGoal;
import com.biit.utils.file.FileReader;
import com.biit.webforms.persistence.entity.Form;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

@Component
@HotBean(priority = 2)
@Qualifier("centrumvoorbewegen")
public class PatientEngineDataSource implements IEngineDataSource {

	@Autowired
	private IDroolsReader droolsReader;

	@Autowired
	private IExaminationResultDao examinationResultDao;

	@Autowired
	private IExaminationFormDao examinationFormDao;

	@Override
	public Map<InfographicDefinition, Set<IParameter>> getValues(Map<InfographicDefinition, Set<IParameter>> parameters, IInfographicEngineContext context)
			throws InvalidParameterException, ElementDoesNotExistsException {
		if (!(context instanceof Appointment) || context == null) {
			throw new InvalidParameterException("Parameter '" + context + "' must be an USMO appointment.");
		}

		Appointment appointment = (Appointment) context;
		if (!appointment.getStatus().isStatusPassed(AppointmentStatus.STARTED)) {
			throw new InvalidAppointmentException("Appointment '" + appointment + "' has not started or it is cancelled.");
		}

		Map<InfographicDefinition, Set<IParameter>> filledParams = new HashMap<InfographicDefinition, Set<IParameter>>();
		for (InfographicDefinition infographicDefinition : parameters.keySet()) {
			if (infographicDefinition.getExaminationFormName() != null) {
				ExaminationForm examinationForm = examinationFormDao.get(appointment.getOrganizationId(), infographicDefinition.getExaminationFormName(),
						infographicDefinition.getExaminationFormVersion());
				if (examinationForm != null) {
					ExaminationResult examinationResult = examinationResultDao.getExaminationResult(appointment, examinationForm);
					if (examinationResult != null) {

						filledParams.put(infographicDefinition, parameters.get(infographicDefinition));

						// Group parameters by type.
						Map<ParameterType, Set<IParameter>> parametersByType = groupParametersByType(filledParams.get(infographicDefinition));

						// Obtain parameters values.
						setDroolsVariablesValues(examinationResult, appointment, parametersByType.get(ParameterType.DROOLS));

						// Obtain goals.
						setGoalsVariablesValues(examinationResult, appointment, infographicDefinition, parametersByType.get(ParameterType.GOAL));

						// Obtain conclusion.
						setUsmoTextsVariablesValues(examinationResult, appointment, parametersByType.get(ParameterType.TEXT));

					} else {
						UsmoLogger.debug(getClass().toString(),
								String.format("Examination result '%s' not found for '%s' ", examinationForm.getDisplayName(), infographicDefinition.getJsonFile()));
					}
				} else {
					UsmoLogger.debug(getClass().toString(), "ExaminationForm '" + infographicDefinition.getExaminationFormName() + "' with version '"
							+ infographicDefinition.getExaminationFormVersion() + "' does not exists.");

				}
			} else {
				filledParams.put(infographicDefinition, parameters.get(infographicDefinition));
			}

		}
		return filledParams;
	}

	private void setUsmoTextsVariablesValues(ExaminationResult examinationResult, Appointment appointment, Set<IParameter> parameters) {
		if (parameters == null || parameters.isEmpty()) {
			return;
		}
		if (examinationResult.getReportContent() != null) {
			for (IParameter parameter : parameters) {
				for (String attribute : parameter.getAttributes().keySet()) {
					if (attribute.equalsIgnoreCase(AttributeType.CONCLUSION.name())) {
						String attributeValue = new GsonBuilder().create().toJson(examinationResult.getReportContent().getConclusion());
						parameter.getAttributes().put(attribute, attributeValue);
						UsmoLogger.debug(getClass().toString(),
								String.format("Conclusion found for '" + parameter.getName() + "' is '" + examinationResult.getReportContent().getConclusion() + "'."));
					} else if (attribute.equalsIgnoreCase(AttributeType.FORMRESULT.name())) {
						String attributeValue = getQuestionsAnswers(examinationResult);
						parameter.getAttributes().put(attribute, attributeValue);
						UsmoLogger.debug(getClass().toString(),
								String.format("Conclusion found for '" + parameter.getName() + "' is '" + examinationResult.getReportContent().getConclusion() + "'."));
					}
				}
			}
		}
	}

	private String getQuestionsAnswers(ExaminationResult examinationResult) {
		//TODO - Can we generalize this?. 
		// - We can't know beforehand which flow would be taken from an examination form.
		List<IQuestionWithAnswers> questionsAnswers = examinationResult.getExaminationResultForm().getFormResult().getQuestionsWithAnswers();
		Gson gson = new GsonBuilder().create();
		JsonArray jsonArray = new JsonArray();
		Form formWithQuestionLabels = loadForm(examinationResult.getExaminationForm());
		for (IQuestionWithAnswers question : questionsAnswers) {
			JsonObject json = new JsonObject();
			json.addProperty("question", formWithQuestionLabels.getChild(question.getPathName()).getLabel());
			examinationResult.getFormResult().getChild(question.getPathName()).getLabel();
			json.addProperty("answer", question.getAnswers().iterator().next());
			jsonArray.add(json);
		}
		return gson.toJson(jsonArray);
	}
	
	private static final String JSON_PATH = "examinations";
	public Form loadForm(ExaminationForm examinationForm) {
		try {
			String file = FileReader.getResource(JSON_PATH + File.separatorChar + examinationForm.getFileName() + ".json", StandardCharsets.UTF_8);
			return Form.fromJson(file);
		} catch (FileNotFoundException e) {
			UsmoLogger.errorMessage(this.getClass().getName(), e);
			return null;
		}
	}

	private void setGoalsVariablesValues(ExaminationResult examinationResult, Appointment appointment, InfographicDefinition infographicDefinition,
			Set<IParameter> parameters) throws ElementDoesNotExistsException {
		if (parameters == null || parameters.isEmpty()) {
			return;
		}
		// Set the goal value/score obtained from drools.
		setDroolsVariablesValues(examinationResult, appointment, parameters);

		// Set user UI selections for desired values from database.
		setGoalsDesiredValue(examinationResult, infographicDefinition, parameters);
	}
	
	/**
	 * Desired value of a goal is defined by a doctor using the UI. Obtain them
	 * from database.
	 * 
	 * @param examinationResult
	 *            examinationResult to search for.
	 * @param infographicDefinition
	 *            infographic definition to search.
	 * @param parameters
	 *            requested parameters
	 */
	private void setGoalsDesiredValue(ExaminationResult examinationResult, InfographicDefinition infographicDefinition, Set<IParameter> parameters) {

		if (examinationResult.getReportContent() != null) {
			for (IParameter parameter : parameters) {
				for (String attribute : parameter.getAttributes().keySet()) {
					for (ReportGoal examinationGoal : examinationResult.getReportContent().getGoals()) {
						if (parameter.getName().toLowerCase().equalsIgnoreCase(examinationGoal.getName().toLowerCase())
								&& examinationResult.getExaminationForm().getFileName().equalsIgnoreCase(examinationGoal.getFormName())) {
							String value = String.format("%.1f", Double.parseDouble(examinationGoal.getDesiredValue()));
							String attributeValue = new GsonBuilder().create().toJson(value);
							parameter.getAttributes().put(attribute, attributeValue);
							UsmoLogger.debug(getClass().toString(),
									String.format("Desired value of goal '" + parameter.getName() + "' is '" + examinationGoal.getDesiredValue() + "'."));
						}
					}
				}
			}
		}
	}

	/**
	 * Search the form structure to find any variable value obtained when
	 * executing the drools rules.
	 * 
	 * @param examinationResult
	 *            examinationResult to search for.
	 * @param appointment
	 *            appointment to get values from.
	 * @param parameters
	 *            requested parameters
	 * @return
	 * @throws ElementDoesNotExistsException
	 */
	private void setDroolsVariablesValues(ExaminationResult examinationResult, Appointment appointment, Set<IParameter> parameters) throws ElementDoesNotExistsException {
		if (examinationResult == null || examinationResult.getFormResult() == null || parameters == null || parameters.isEmpty()) {
			return;
		}
		// Get the XML from drools
		if (appointment == null || appointment.getPatient() == null) {
			throw new ElementDoesNotExistsException("Appointment without patient found");
		}

		examinationResult.getFormResult();
		String droolsAnswer = droolsReader.getResultsFromDrools(examinationResult.getFormResult(), appointment.getPatient().getPatientId());
		if (droolsAnswer == null || droolsAnswer.length() == 0) {
			UsmoLogger.warning(getClass().getName(), "No response for: " + examinationResult.getFormResult().toJson());
		} else {
			try {
				DocumentBuilderFactory domFactory = DocumentBuilderFactory.newInstance();
				domFactory.setNamespaceAware(true);
				DocumentBuilder builder = domFactory.newDocumentBuilder();
				Document document = builder.parse(new StringStreamSource(droolsAnswer).getInputStream());
				XPath xpath = XPathFactory.newInstance().newXPath();
				for (TreeObject formElement : examinationResult.getFormResult().getAllChildrenInHierarchy()) {
					for (IParameter parameter : parameters) {
						// Search for any variable defined in the parameters
						for (String attribute : parameter.getAttributes().keySet()) {
							if (parameter.getName() != null && parameter.getName().equalsIgnoreCase(formElement.getName())) {
								String path = formElement.getXPath() + "/variables/" + attribute + "/text()";
								UsmoLogger.debug(this.getClass().getName(), "Searching variable in '" + path + "'.");
								XPathExpression formulaExpression = xpath.compile(path);
								String value = (String) formulaExpression.evaluate(document, XPathConstants.STRING);

								if (value != null && value.length() > 0) {
									UsmoLogger.debug(getClass().toString(), "Expression '" + path + "' has a value of '" + value.trim() + "'.");
									// If the value is a number, format it to 1
									// decimal position
									try {
										Double parsedValue = Double.parseDouble(value);
										value = String.format("%.1f", parsedValue);
									} catch (NumberFormatException e) {
										UsmoLogger.debug(getClass().getName(), "Cannot parse '" + value + "' to Double, keep going");
									}
									String attributeValue = new GsonBuilder().create().toJson(value.trim());
									parameter.getAttributes().put(attribute, attributeValue);
								}
							}
						}
					}
				}
			} catch (ParserConfigurationException | XPathExpressionException | IOException | SAXException e) {
				UsmoLogger.errorMessage(this.getClass(), e);
			}
		}
	}

	private Map<ParameterType, Set<IParameter>> groupParametersByType(Set<IParameter> parameters) throws InvalidParameterException {
		Map<ParameterType, Set<IParameter>> parametersByType = new HashMap<>();
		for (IParameter parameter : parameters) {
			if (parameter.getType().equalsIgnoreCase(ParameterType.DROOLS.name())) {
				if (parametersByType.get(ParameterType.DROOLS) == null) {
					parametersByType.put(ParameterType.DROOLS, new HashSet<IParameter>());
				}
				parametersByType.get(ParameterType.DROOLS).add(parameter);
			} else if (parameter.getType().equalsIgnoreCase(ParameterType.GOAL.name())) {
				if (parametersByType.get(ParameterType.GOAL) == null) {
					parametersByType.put(ParameterType.GOAL, new HashSet<IParameter>());
				}
				parametersByType.get(ParameterType.GOAL).add(parameter);
			} else if (parameter.getType().equalsIgnoreCase(ParameterType.TEXT.name())) {
				if (parametersByType.get(ParameterType.TEXT) == null) {
					parametersByType.put(ParameterType.TEXT, new HashSet<IParameter>());
				}
				parametersByType.get(ParameterType.TEXT).add(parameter);
			} else {
				throw new InvalidParameterException("Parameter '" + parameter + "' has type '" + parameter.getType() + "' and it is not implemented!");
			}
		}
		return parametersByType;
	}
}
