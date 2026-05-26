package in.lattice.baatcheet.recaptcha.response;

public record ReCaptchaResponse(Boolean success,String challenge_ts,String hostname,Double score, String action) {
}
