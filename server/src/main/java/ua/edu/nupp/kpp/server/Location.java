package ua.edu.nupp.kpp.server;

public class Location {
    private Long id;
    private String code;
    private String street;
    private String district;

    public Location() {
    }

    public Location(Long id, String code, String street, String district) {
        this.id = id;
        this.code = code;
        this.street = street;
        this.district = district;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }
}
