package hac.project.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/manageComment")
public class AdminControllerComment {

    @GetMapping()
    public String showManageCommentsPage() {
        return "admin/manageComment";
    }
}
