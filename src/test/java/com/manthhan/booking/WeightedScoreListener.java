package com.manthhan.booking;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;

import java.util.HashMap;
import java.util.Map;

public class WeightedScoreListener implements TestExecutionListener {
    private static final Map<String, Integer> WEIGHTS = Map.of(
            "basic", 1,
            "validation", 2,
            "business", 3,
            "state", 4,
            "concurrency", 5,
            "performance", 5
    );

    private int earned = 0;
    private int possible = 0;

    @Override
    public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult result) {
        if (!testIdentifier.isTest()) {
            return;
        }
        int weight = weightOf(testIdentifier);
        if (result.getStatus() == TestExecutionResult.Status.SUCCESSFUL) {
            earned += weight;
            possible += weight;
        } else if (result.getStatus() == TestExecutionResult.Status.FAILED) {
            possible += weight;
        }
    }

    private int weightOf(TestIdentifier testIdentifier) {
        var tags = testIdentifier.getTags().stream().map(t -> t.getName()).toList();
        if (tags.contains("baseline")) {
            return 0;
        }
        for (Map.Entry<String, Integer> entry : WEIGHTS.entrySet()) {
            if (tags.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return 0;
    }

    @Override
    public void testPlanExecutionFinished(TestPlan testPlan) {
        System.out.println("================ weighted score: " + earned + "/" + possible + " ================");
    }
}
