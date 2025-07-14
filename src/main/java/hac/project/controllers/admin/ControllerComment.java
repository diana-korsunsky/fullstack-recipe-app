package hac.project.controllers.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller responsible for displaying the comment management page in the admin panel.
 */
@Controller("AdminCommentController")
@RequestMapping("admin/manageComment")
public class ControllerComment {

    /**
     * Handles GET requests to the comment management page.
     *
     * @return the name of the Thymeleaf view for managing comments
     */
    @GetMapping()
    public String showManageCommentsPage() {
        return "admin/manageComment";
    }
}
