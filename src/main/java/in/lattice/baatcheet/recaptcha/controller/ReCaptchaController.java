package in.lattice.baatcheet.recaptcha.controller;

import in.lattice.baatcheet.config.CookieManager;
import in.lattice.baatcheet.config.VisitorEnum;
import in.lattice.baatcheet.recaptcha.service.ReCaptchaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.Map;

@RequestMapping("/recaptcha")
@RestController
@CrossOrigin("*")
public class ReCaptchaController {

    private final ReCaptchaService reCaptchaService;
    private final CookieManager cookieManager;

    public ReCaptchaController(ReCaptchaService reCaptchaService, CookieManager cookieManager) {
        this.reCaptchaService = reCaptchaService;
        this.cookieManager = cookieManager;
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String,String>> validateReCaptcha(@RequestParam("g-recaptcha-response") String reCaptchaToken, HttpServletRequest request){
            Map<String,String> response = new HashMap<>();
        try{
            String userType = cookieManager.getUserTypeFromCookie(request);
            if(VisitorEnum.USER.toString().equals(userType)){
                response.put("message","Validation not required for USER");
                return ResponseEntity.ok(response);
            }

            boolean isValidReCaptcha = reCaptchaService.validateReCaptcha(reCaptchaToken);

            if(isValidReCaptcha){
                response.put("message","reCaptcha validated successfully");
                return ResponseEntity.ok(response);
            }
            else{
                response.put("message","reCaptcha validation failed");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        }catch (RestClientException e){
            response.put("message","An error occurred while verifying reCaptcha: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }catch (Exception e){
            response.put("message","An unexpected error occurred");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }

    }

}
