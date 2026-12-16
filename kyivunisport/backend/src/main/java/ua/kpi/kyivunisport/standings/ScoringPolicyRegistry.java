package ua.kpi.kyivunisport.standings;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Знаходить реалізацію ScoringPolicy за кодом; Spring автоматично підставляє всі реалізації. */
@Component
public class ScoringPolicyRegistry {
    private final Map<String, ScoringPolicy> byCode;

    public ScoringPolicyRegistry(List<ScoringPolicy> policies) {
        this.byCode = policies.stream().collect(Collectors.toMap(ScoringPolicy::code, Function.identity()));
    }

    public ScoringPolicy get(String code) {
        ScoringPolicy policy = byCode.get(code);
        if (policy == null) {
            throw new IllegalArgumentException("Невідомий регламент очок: " + code);
        }
        return policy;
    }
}
