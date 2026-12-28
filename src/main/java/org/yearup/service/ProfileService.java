
package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    // Creates a new profile
    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    // Retrieves a profile using the user's ID
    public Profile getByUserId(int userId)
    {
        return profileRepository.findById(userId).orElse(null);
    }

    // Updates an existing profile or creates one if it doesn't exist
    public Profile update(Profile profile)
    {
        return profileRepository.save(profile);
    }
}
