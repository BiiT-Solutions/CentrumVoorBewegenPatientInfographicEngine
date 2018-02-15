package com.biit.infographic.engine.patient.centrumvoorbewegen;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.biit.form.entity.IQuestionWithAnswers;
import com.biit.usmo.logger.UsmoLogger;
import com.biit.usmo.persistence.entity.ExaminationForm;
import com.biit.usmo.persistence.entity.ExaminationResult;
import com.biit.utils.file.FileReader;
import com.biit.webforms.persistence.entity.Form;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

public class ExaminationResultToInfographicsQuestionnaire {

	private static final String JSON_PATH = "examinations";
	
	public static String getQuestionsAnswers(ExaminationResult examinationResult) {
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
	
	public static Form loadForm(ExaminationForm examinationForm) {
		try {
			String file = FileReader.getResource(JSON_PATH + File.separatorChar + examinationForm.getFileName() + ".json", StandardCharsets.UTF_8);
			return Form.fromJson(file);
		} catch (FileNotFoundException e) {
			UsmoLogger.errorMessage(ExaminationResultToInfographicsQuestionnaire.class.getName(), e);
			return null;
		}
	}
}
