package ua.edu.nupp.kpp.client;

/** Значення збігаються з серверним enum DefectState: вони передаються через JSON. */
public enum DefectState {
    REPORTED,
    VERIFIED,
    REPAIR_PLANNED,
    FIXED
}
