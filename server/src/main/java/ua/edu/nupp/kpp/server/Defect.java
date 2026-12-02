package ua.edu.nupp.kpp.server;

public class Defect {
    private Long id;
    private long locationId;
    private String defectType;
    private double trafficPerDay;
    private double capacityPerDay;
    private double severityScore;
    private double accidentScore;
    private DefectState state;
    private double f1;
    private double priorityIndex;

    public Defect() {
    }

    public Defect(Long id,
                  long locationId,
                  String defectType,
                  double trafficPerDay,
                  double capacityPerDay,
                  double severityScore,
                  double accidentScore,
                  DefectState state,
                  double f1,
                  double priorityIndex) {
        this.id = id;
        this.locationId = locationId;
        this.defectType = defectType;
        this.trafficPerDay = trafficPerDay;
        this.capacityPerDay = capacityPerDay;
        this.severityScore = severityScore;
        this.accidentScore = accidentScore;
        this.state = state;
        this.f1 = f1;
        this.priorityIndex = priorityIndex;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getLocationId() {
        return locationId;
    }

    public void setLocationId(long locationId) {
        this.locationId = locationId;
    }

    public String getDefectType() {
        return defectType;
    }

    public void setDefectType(String defectType) {
        this.defectType = defectType;
    }

    public double getTrafficPerDay() {
        return trafficPerDay;
    }

    public void setTrafficPerDay(double trafficPerDay) {
        this.trafficPerDay = trafficPerDay;
    }

    public double getCapacityPerDay() {
        return capacityPerDay;
    }

    public void setCapacityPerDay(double capacityPerDay) {
        this.capacityPerDay = capacityPerDay;
    }

    public double getSeverityScore() {
        return severityScore;
    }

    public void setSeverityScore(double severityScore) {
        this.severityScore = severityScore;
    }

    public double getAccidentScore() {
        return accidentScore;
    }

    public void setAccidentScore(double accidentScore) {
        this.accidentScore = accidentScore;
    }

    public DefectState getState() {
        return state;
    }

    public void setState(DefectState state) {
        this.state = state;
    }

    public double getF1() {
        return f1;
    }

    public void setF1(double f1) {
        this.f1 = f1;
    }

    public double getPriorityIndex() {
        return priorityIndex;
    }

    public void setPriorityIndex(double priorityIndex) {
        this.priorityIndex = priorityIndex;
    }
}
