package com.biit.infographic.engine.patient.centrumvoorbewegen.mock;

import java.io.FileNotFoundException;
import java.nio.charset.Charset;
import java.util.Collection;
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

public class ExaminationResultDao implements com.biit.usmo.persistence.dao.ExaminationResultRepository {
	public static final String FORMRESULT_RESOURCE = "FMS_FormResult.json";
	public static final String REPORT_CONCLUSION = "This is a conclusion";
	public static final String GOAL_NAME = ParameterName.FMS_GOAL.name();
	public static final String GOAL_DESIRED_VALUE = "5";


	@Override
	public ExaminationResult findById(Long aLong) {
		return null;
	}

	@Override
	public Collection<ExaminationResult> findAllByAppointment(Appointment appointment) {
		return null;
	}

	@Override
	public ExaminationResult findByAppointmentAndExaminationForm(Appointment appointment, ExaminationForm examinationForm) {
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
	public Collection<ExaminationResult> findAllByPatient(Patient patient) {
		return null;
	}

	@Override
	public int deleteByAppointment(Appointment appointment) {
		return 0;
	}

	@Override
	public int countByExaminationForm(ExaminationForm examinationForm) {
		return 0;
	}

	@Override
	public <S extends ExaminationResult> S save(S s) {
		return null;
	}

	@Override
	public <S extends ExaminationResult> Iterable<S> save(Iterable<S> iterable) {
		return null;
	}

	@Override
	public ExaminationResult findOne(Long aLong) {
		return null;
	}

	@Override
	public boolean exists(Long aLong) {
		return false;
	}

	@Override
	public Iterable<ExaminationResult> findAll() {
		return null;
	}

	@Override
	public Iterable<ExaminationResult> findAll(Iterable<Long> iterable) {
		return null;
	}

	@Override
	public long count() {
		return 0;
	}

	@Override
	public void delete(Long aLong) {

	}

	@Override
	public void delete(ExaminationResult examinationResult) {

	}

	@Override
	public void delete(Iterable<? extends ExaminationResult> iterable) {

	}

	@Override
	public void deleteAll() {

	}
}
