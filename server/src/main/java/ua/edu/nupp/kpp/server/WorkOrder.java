package ua.edu.nupp.kpp.server;

public class WorkOrder {
    private Long id;
    private long defectId;
    private long crewId;
    private String description;
    private String plannedDate;

    public WorkOrder() {
    }

    public WorkOrder(Long id,
                     long defectId,
                     long crewId,
                     String description,
                     String plannedDate) {
        this.id = id;
        this.defectId = defectId;
        this.crewId = crewId;
        this.description = description;
        this.plannedDate = plannedDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getDefectId() {
        return defectId;
    }

    public void setDefectId(long defectId) {
        this.defectId = defectId;
    }

    public long getCrewId() {
        return crewId;
    }

    public void setCrewId(long crewId) {
        this.crewId = crewId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPlannedDate() {
        return plannedDate;
    }

    public void setPlannedDate(String plannedDate) {
        this.plannedDate = plannedDate;
    }
}
