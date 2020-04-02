package com.biit.infographic.engine.patient.centrumvoorbewegen.mock;

import java.io.FileNotFoundException;
import java.nio.charset.Charset;
import java.util.List;

import javax.persistence.EntityManager;

import com.biit.form.result.FormResult;
import com.biit.infographic.engine.patient.centrumvoorbewegen.definitions.ParameterName;
import com.biit.persistence.entity.exceptions.ElementCannotBeRemovedException;
import com.biit.usmo.logger.UsmoLogger;
import com.biit.usmo.persistence.entity.Appointment;
import com.biit.usmo.persistence.entity.ExaminationForm;
import com.biit.usmo.persistence.entity.ExaminationResult;
import com.biit.usmo.persistence.entity.ExaminationResultForm;
import com.biit.usmo.persistence.entity.Patient;
import com.biit.usmo.persistence.entity.ReportContent;
import com.biit.usmo.persistence.entity.ReportGoal;
import com.biit.usmo.persistence.entity.exceptions.TruncatedConclusion;
import com.biit.utils.file.FileReader;

public class ExaminationResultDao implements com.biit.usmo.persistence.dao.IExaminationResultDao {
	public static final String FORMRESULT_RESOURCE = "FMS_FormResult.json";
	public static final String REPORT_CONCLUSION = "This is a conclusion";
	public static final String GOAL_NAME = ParameterName.FMS_GOAL.name();
	public static final String GOAL_DESIRED_VALUE = "5";

	@Override
	public void makeTransient(ExaminationResult entity) throws ElementCannotBeRemovedException {
	}

	@Override
	public ExaminationResult makePersistent(ExaminationResult entity) {
		return null;
	}

	@Override
	public ExaminationResult merge(ExaminationResult entity) {
		return null;
	}

	@Override
	public ExaminationResult get(Long id) {
		return null;
	}

	@Override
	public int getRowCount() {
		return 1;
	}

	@Override
	public List<ExaminationResult> getAll() {
		return null;
	}

	@Override
	public void evictAllCache() {
	}

	@Override
	public EntityManager getEntityManager() {
		return null;
	}

	@Override
	public void evictCache() {
	}

	@Override
	public List<ExaminationResult> getAll(Appointment appointment) {
		return null;
	}

	@Override
	public ExaminationResult getExaminationResult(Appointment appointment, ExaminationForm examinationForm) {
		ExaminationResult examinationResult = new ExaminationResult();
		FormResult formResult;
		try {
			formResult = (FormResult) FormResult.fromJson(FileReader.getResource(FORMRESULT_RESOURCE, Charset.defaultCharset()));
			ExaminationResultForm examinationResultForm = new ExaminationResultForm(examinationForm, formResult);

			try {
				examinationResult.setReportContent(new ReportContent(REPORT_CONCLUSION));
			} catch (TruncatedConclusion e) {
				// Not possible.
			}

			ReportGoal reportGoal = new ReportGoal(GOAL_NAME, ExaminationFormDao.EXAMINATIONFORM_NAME, "Number");
			reportGoal.setDesiredValue(GOAL_DESIRED_VALUE);
			examinationResult.getReportContent().addGoal(reportGoal);

			examinationResult.setAppointment(appointment);
			examinationResult.setExaminationResultForm(examinationResultForm);
		} catch (FileNotFoundException e) {
			UsmoLogger.errorMessage(this.getClass().getName(), e);
		}
		return examinationResult;
	}

	@Override
	public ExaminationResult getByComparatorId(String arg0) {
		return null;
	}

	@Override
	public List<ExaminationResult> getAll(Patient patient) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int makeTransientBy(Appointment appointment) {
		return 0;
	}

	@Override
	public int getRowCount(ExaminationForm examinationForm) {
		// TODO Auto-generated method stub
		return 0;
	}
}
