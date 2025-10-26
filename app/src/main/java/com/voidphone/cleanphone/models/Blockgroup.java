package com.voidphone.cleanphone.models;

/**
 * Model class representing a Blockgroup
 */
public class Blockgroup {
    private String name;
    private int timesPerDay;
    private int minutesPerSession;
    private int lockDays;
    
    public Blockgroup() {
        this.timesPerDay = 0;
        this.minutesPerSession = 0;
        this.lockDays = 0;
    }
    
    public Blockgroup(String name) {
        this.name = name;
        this.timesPerDay = 0;
        this.minutesPerSession = 0;
        this.lockDays = 0;
    }
    
    public Blockgroup(String name, int timesPerDay, int minutesPerSession, int lockDays) {
        this.name = name;
        this.timesPerDay = timesPerDay;
        this.minutesPerSession = minutesPerSession;
        this.lockDays = lockDays;
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public int getTimesPerDay() {
        return timesPerDay;
    }
    
    public int getMinutesPerSession() {
        return minutesPerSession;
    }
    
    public int getLockDays() {
        return lockDays;
    }
    
    // Setters
    public void setName(String name) {
        this.name = name;
    }
    
    public void setTimesPerDay(int timesPerDay) {
        this.timesPerDay = Math.max(0, timesPerDay);
    }
    
    public void setMinutesPerSession(int minutesPerSession) {
        this.minutesPerSession = Math.max(0, minutesPerSession);
    }
    
    public void setLockDays(int lockDays) {
        this.lockDays = Math.max(0, lockDays);
    }
    
    @Override
    public String toString() {
        return "Blockgroup{" +
                "name='" + name + '\'' +
                ", timesPerDay=" + timesPerDay +
                ", minutesPerSession=" + minutesPerSession +
                ", lockDays=" + lockDays +
                '}';
    }
}
