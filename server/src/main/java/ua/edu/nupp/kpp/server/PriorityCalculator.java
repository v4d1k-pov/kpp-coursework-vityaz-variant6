package ua.edu.nupp.kpp.server;

/**
 * Розрахунок інтегрального показника пріоритету усунення дефекту:
 * I = 0,40·F1 + 0,35·F2 + 0,25·F3, де F1, F2, F3 належать діапазону 0..100.
 */
public final class PriorityCalculator {

    private PriorityCalculator() {
    }

    /**
     * F1 — інтенсивність руху як відсоток завантаження ділянки:
     * max(0; min(100; trafficPerDay / capacityPerDay · 100)).
     */
    public static double factor1(double trafficPerDay, double capacityPerDay) {
        if (!(trafficPerDay >= 0) || !(capacityPerDay > 0)) {
            throw new IllegalArgumentException(
                    "Інтенсивність руху має бути ≥ 0, пропускна здатність — > 0");
        }
        double value = trafficPerDay / capacityPerDay * 100.0;
        return Math.max(0.0, Math.min(100.0, value));
    }

    /** Інтегральний показник I, округлений до двох знаків після коми. */
    public static double calculate(double f1, double f2, double f3) {
        if (!inRange(f1) || !inRange(f2) || !inRange(f3)) {
            throw new IllegalArgumentException(
                    "Фактори F1, F2 і F3 мають бути в діапазоні 0..100");
        }
        double result = 0.40 * f1 + 0.35 * f2 + 0.25 * f3;
        return Math.round(result * 100.0) / 100.0;
    }

    private static boolean inRange(double value) {
        return value >= 0 && value <= 100;
    }
}
