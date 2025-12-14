package client.roasted_arena.controllers;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Custom Error Controller
 */
@Controller
@Slf4j
public class ErrorController implements org.springframework.boot.web.servlet.error.ErrorController {

    /**
     * Handle error and return error view
     *
     * @param request
     * @param model
     * @return error view
     */
    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {

        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object errorMessage = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);

        String errorTitle = "Oops! Something went wrong";
        String errorDescription = "We're sorry, something went wrong. Please try again.";
        String viewName = "error/generic";

        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());
            model.addAttribute("statusCode", statusCode);

            log.error("Error code: {}", statusCode);

            // 404 Page
            if (statusCode == HttpStatus.NOT_FOUND.value()) {
                errorTitle = "Oops! Creation not found";
                errorDescription = "Your creation not found, or the page has been moved.";
                viewName = "error/404";
            }
            // 500 Page
            else if (statusCode == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
                errorTitle = "Something went wrong";
                errorDescription = "We're sorry, something went wrong. Please try again.";
                viewName = "error/500";
            }
        }

        model.addAttribute("errorTitle", errorTitle);
        model.addAttribute("errorDescription", errorDescription);

        return viewName;
    }
}