
package com.example.Swamat_Online_Voting_System.config;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.web.authentication.WebAuthenticationDetails;

public class CustomWebAuthenticationDetails
        extends WebAuthenticationDetails {

    private final String selectedRole;

    public CustomWebAuthenticationDetails(HttpServletRequest request) {
        super(request);
        this.selectedRole = request.getParameter("role");
    }

    public String getSelectedRole() {
        return selectedRole;
    }
}
