
package org.yearup.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Profile;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController
{
    private final ProfileService profileService;
    private final UserService userService;

    public ProfileController(ProfileService profileService, UserService userService)
    {
        this.profileService = profileService;
        this.userService = userService;
    }

    // GET /profile
    @GetMapping
    public Profile getProfile(Principal principal)
    {
        int userId = userService.getIdByUsername(principal.getName());

        Profile profile = profileService.getByUserId(userId);

        if (profile == null)
        {
            profile = new Profile();
            profile.setUserId(userId);
            profile = profileService.create(profile);
        }

        return profile;
    }

    // PUT /profile
    @PutMapping
    public Profile updateProfile(Principal principal, @RequestBody Profile profile)
    {
        int userId = userService.getIdByUsername(principal.getName());

        // Always associate the profile with the logged-in user
        profile.setUserId(userId);

        return profileService.update(profile);
    }
}
