package ibs124.spring_security_demystified;

import static ibs124.spring_security_demystified.Constant.*;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class Controller {

    @GetMapping(URL_PUBLIC)
    public String publicPage() {
        return BODY_PUBLIC;
    }

    @GetMapping(URL_PRIVATE)
    public String privatePage(Authentication auth) {
        return BODY_PRIVATE + AppUtils.getName(auth);
    }

}
