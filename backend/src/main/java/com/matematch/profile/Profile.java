package com.matematch.profile;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("profiles")
public class Profile {
    @Id private String id;
    @Indexed(unique = true) private String userId;
    private String displayName;
    private String occupation;
    private String bio;
    private String area;
    private Integer monthlyBudget;
    private String moveInDate;
    private String cleanliness = "TIDY";
    private String sleepSchedule = "NORMAL";
    private String foodPreference = "NO_PREFERENCE";
    private String smokingPreference = "NON_SMOKING";
    private String petPreference = "NO_PREFERENCE";
    private String guestPreference = "OCCASIONAL";
    private String workRoutine = "HYBRID";

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public Integer getMonthlyBudget() { return monthlyBudget; }
    public void setMonthlyBudget(Integer monthlyBudget) { this.monthlyBudget = monthlyBudget; }
    public String getMoveInDate() { return moveInDate; }
    public void setMoveInDate(String moveInDate) { this.moveInDate = moveInDate; }
    public String getCleanliness() { return cleanliness; }
    public void setCleanliness(String cleanliness) { this.cleanliness = cleanliness; }
    public String getSleepSchedule() { return sleepSchedule; }
    public void setSleepSchedule(String sleepSchedule) { this.sleepSchedule = sleepSchedule; }
    public String getFoodPreference() { return foodPreference; }
    public void setFoodPreference(String foodPreference) { this.foodPreference = foodPreference; }
    public String getSmokingPreference() { return smokingPreference; }
    public void setSmokingPreference(String smokingPreference) { this.smokingPreference = smokingPreference; }
    public String getPetPreference() { return petPreference; }
    public void setPetPreference(String petPreference) { this.petPreference = petPreference; }
    public String getGuestPreference() { return guestPreference; }
    public void setGuestPreference(String guestPreference) { this.guestPreference = guestPreference; }
    public String getWorkRoutine() { return workRoutine; }
    public void setWorkRoutine(String workRoutine) { this.workRoutine = workRoutine; }
}
