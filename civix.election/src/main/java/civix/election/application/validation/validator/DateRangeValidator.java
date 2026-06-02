/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.election.application.validation.validator;

import civix.election.application.validation.annotation.ValidDateRange;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Field;
import java.util.Date;

/**
 *
 * @author A1047782
 */
public class DateRangeValidator implements ConstraintValidator<ValidDateRange, Object> {

    private String startField;
    private String endField;

    @Override
    public void initialize(ValidDateRange constraintAnnotation) {
        this.startField = constraintAnnotation.start();
        this.endField = constraintAnnotation.end();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {

        try {
            Field start = value.getClass().getDeclaredField(startField);
            Field end = value.getClass().getDeclaredField(endField);

            start.setAccessible(true);
            end.setAccessible(true);

            Date startDate = (Date) start.get(value);
            Date endDate = (Date) end.get(value);

            String errorMessage = null;
            boolean isValid = true;
            if (startDate == null && endDate == null) {
                return true;
            } else if (startDate == null && endDate != null) {
                isValid = false;
                errorMessage = "La date de début doit être renseignée.";
            } else if (startDate != null && endDate == null) {
                isValid = false;
                errorMessage = "La date de fin doit être renseignée";
            } else if (startDate.getTime() >= endDate.getTime()) {
                isValid = false;
                errorMessage = "La date de début doit être antérieure à la date de fin.";
            }

            if (isValid == false) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(errorMessage).addConstraintViolation();
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
