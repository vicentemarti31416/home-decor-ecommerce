package vcn.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    @Value("${urls.public-url}")
    private String publicUrl;

    @ModelAttribute("publicUrl")
    public String publicUrl() {
        return publicUrl;
    }
}