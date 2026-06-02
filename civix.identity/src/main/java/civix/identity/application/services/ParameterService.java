/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.application.services;

import civix.core.constantes.ErrorCodes;
import civix.core.exception.BusinessException;
import civix.core.model.entities.Parameter;
import civix.identity.infrastructure.repository.ParameterRepository;
import java.time.Instant;
import java.util.Arrays;
import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author A1047782
 */
@Service
public class ParameterService {

    @Autowired
    private ParameterRepository parameterRepository;

    public Date getExpiresAt(String paramInput1) {
        Parameter delayPram = getDelayParam(paramInput1);
        if (delayPram != null) {
            long delayValue = Long.parseLong(delayPram.getOutput1());
            return Date.from(Instant.now().plusSeconds(delayValue));
        }
        return Date.from(Instant.MAX);
    }

    public Parameter getDelayParam(String paramInput1) {
        return parameterRepository.findParam(paramInput1, null, null, null, null).orElseThrow(()
                -> new BusinessException(404, ErrorCodes.NO_DATA_FOUND, "Le parametre " + paramInput1 + "n'est pas définit"));
    }

    public Parameter getParam(String input1, String input2, String input3, String input4, String input5) {
        return parameterRepository.findParam(input1, input2, input3, input4, input5).orElseThrow(()
                -> new BusinessException(404, ErrorCodes.NO_DATA_FOUND, "Aucun parametre trouvée avec ces entrée" + Arrays.toString(new String[]{input1, input2, input3, input4, input5})));
    }
}
