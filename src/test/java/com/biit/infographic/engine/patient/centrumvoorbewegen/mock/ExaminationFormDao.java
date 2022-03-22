package com.biit.infographic.engine.patient.centrumvoorbewegen.mock;

import java.util.List;
import java.util.Objects;

import javax.persistence.EntityManager;

import com.biit.persistence.entity.exceptions.ElementCannotBeRemovedException;
import com.biit.usmo.persistence.entity.ExaminationForm;

public class ExaminationFormDao implements com.biit.usmo.persistence.dao.IExaminationFormDao {
    public final static String EXAMINATIONFORM_NAME = "100 FMS Scoring Form";
    public final static Long EXAMINATIONFORM_VERSION = 1L;

    @Override
    public void makeTransient(ExaminationForm entity) {

    }

    @Override
    public ExaminationForm makePersistent(ExaminationForm entity) {
        return null;
    }

    @Override
    public ExaminationForm merge(ExaminationForm entity) {
        return null;
    }

    @Override
    public ExaminationForm get(Long id) {
        return null;
    }

    @Override
    public int getRowCount() {
        return 0;
    }

    @Override
    public List<ExaminationForm> getAll() {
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
    public List<ExaminationForm> getAll(Long organization) {
        return null;
    }

    @Override
    public ExaminationForm get(Long organizationId, String fileName, Long version) {
        if (!Objects.equals(fileName, EXAMINATIONFORM_NAME) || !Objects.equals(version, EXAMINATIONFORM_VERSION)) {
            return null;
        }
        ExaminationForm examinationForm = new ExaminationForm();
        examinationForm.setFileName(EXAMINATIONFORM_NAME);
        examinationForm.setVersion(EXAMINATIONFORM_VERSION);
        return examinationForm;
    }

    @Override
    public ExaminationForm getByComparatorId(String arg0) {
        return null;
    }
}
