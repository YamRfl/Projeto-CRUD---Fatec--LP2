package world.model;

public class CountryLanguage {
    public String CountryCode;
    public String Language;
    public String IsOfficial;
    public float Percentage;

    // Getters e Setters
    public String getCountryCode() { return CountryCode; }
    public void setCountryCode(String CountryCode) { this.CountryCode = CountryCode; }
    public String getLanguage() { return Language; }
    public void setLanguage(String Language) { this.Language = Language; }
    public String getIsOfficial() { return IsOfficial; }
    public void setIsOfficial(String IsOfficial) { this.IsOfficial = IsOfficial; }
    public float getPercentage() { return Percentage; }
    public void setPercentage(float Percentage) { this.Percentage = Percentage; }
}