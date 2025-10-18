package org.example.config;

public class Config {
    private String dbConnectionString;
    private String dbUsername;
    private String dbPassword;


    public Config() {}




    public String getDbConnectionString() {
        return dbConnectionString;
    }

    public String getDbUsername() {
        return dbUsername;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public void setDbConnectionString(String dbConnectionString) {
        this.dbConnectionString = dbConnectionString;
    }

    public void setDbUsername(String dbUsername) {
        this.dbUsername = dbUsername;
    }

    public void setDbPassword(String dbPassword) {
        this.dbPassword = dbPassword;
    }
}
