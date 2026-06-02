/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package civix.election.presentation.web.annotation;

import io.swagger.v3.oas.annotations.Parameter;
import java.lang.annotation.*;

/**
 *
 * @author A1047782
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Parameter(hidden = true)
public @interface CurrentSession {
}


