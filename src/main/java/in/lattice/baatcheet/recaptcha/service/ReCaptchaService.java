package in.lattice.baatcheet.recaptcha.service;

import org.springframework.http.ResponseEntity;

public interface ReCaptchaService {

    boolean validateReCaptcha(String reCaptchaToken);

}
