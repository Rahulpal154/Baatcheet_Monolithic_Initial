package in.lattice.baatcheet.recaptcha.service.impl;

import in.lattice.baatcheet.recaptcha.response.ReCaptchaResponse;
import in.lattice.baatcheet.recaptcha.service.ReCaptchaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class ReCaptchaServiceImpl implements ReCaptchaService {

    @Value("${recaptcha.secret}")
    private String reCaptchaSecret;

    private static final String RECAPTCHA_VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";

    @Override
    public boolean validateReCaptcha(String reCaptchaToken) throws RestClientException {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String,String> map = new LinkedMultiValueMap<>();
        map.add("secret", reCaptchaSecret);
        map.add("response",reCaptchaToken);
        HttpEntity<MultiValueMap<String,String>> entity = new HttpEntity<>(map,headers);
        ResponseEntity<ReCaptchaResponse> response = restTemplate.exchange(RECAPTCHA_VERIFY_URL,
                HttpMethod.POST,
                entity,
                ReCaptchaResponse.class);

        ReCaptchaResponse responseBody = response.getBody();

        if(responseBody==null || Boolean.FALSE.equals(responseBody.success())){
            throw new RestClientException("Invalid reCaptcha response");
        }

        Double score = responseBody.score();
        //String action = responseBody.action();


        //custom validation
        return (score >= 0.8);

    }
}
