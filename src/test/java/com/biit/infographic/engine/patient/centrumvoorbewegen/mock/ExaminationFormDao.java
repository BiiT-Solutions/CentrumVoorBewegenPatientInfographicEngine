package com.biit.infographic.engine.patient.centrumvoorbewegen.mock;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

import javax.persistence.EntityManager;

import com.biit.persistence.entity.exceptions.ElementCannotBeRemovedException;
import com.biit.usmo.persistence.entity.ExaminationForm;

public class ExaminationFormDao implements com.biit.usmo.persistence.dao.ExaminationFormRepository {
	public final static String EXAMINATIONFORM_NAME = "100 FMS Scoring Form";
	public final static Long EXAMINATIONFORM_VERSION = 1l;


	@Override
	public Collection<ExaminationForm> findAllByOrganizationId(Long aLong) {
		return null;
	}

	@Override
	public ExaminationForm findByOrganizationIdAndFileNameAndVersion(Long organizationId, String fileName, Long version) {
		if (!Objects.equals(fileName, EXAMINATIONFORM_NAME) || !Objects.equals(version, EXAMINATIONFORM_VERSION)) {
			return null;
		}
		ExaminationForm examinationForm = new ExaminationForm();
		examinationForm.setFileName(EXAMINATIONFORM_NAME);
		examinationForm.setVersion(EXAMINATIONFORM_VERSION);
		return examinationForm;
	}

	@Override
	public ExaminationForm findByComparationId(String s) {
		return null;
	}

	@Override
	public <S extends ExaminationForm> S save(S s) {
		return null;
	}

	@Override
	public <S extends ExaminationForm> Iterable<S> save(Iterable<S> iterable) {
		return null;
	}

	@Override
	public ExaminationForm findOne(Long aLong) {
		return null;
	}

	@Override
	public boolean exists(Long aLong) {
		return false;
	}

	@Override
	public Iterable<ExaminationForm> findAll() {
		return null;
	}

	@Override
	public Iterable<ExaminationForm> findAll(Iterable<Long> iterable) {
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
	public void delete(ExaminationForm examinationForm) {

	}

	@Override
	public void delete(Iterable<? extends ExaminationForm> iterable) {

	}

	@Override
	public void deleteAll() {

	}
}
