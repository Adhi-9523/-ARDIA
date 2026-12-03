
package com.ardia.agent;

import com.ardia.memory.ExecutionRepository;
import com.ardia.model.ResearchExecution;
import com.ardia.tools.ResearchTools;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AutonomousResearchAgentTest {

    @Test
    void rejectsBlankGoal() {

        var agent = new AutonomousResearchAgent(
                mock(Reasoner.class),
                mock(ResearchTools.class),
                mock(ExecutionRepository.class),
                new SimpleMeterRegistry(),
                3
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> agent.run(" ")
        );
    }

    @Test
    void fallbackStillPersistsAndReportsLimitations()
            throws Exception {

        Reasoner reasoner = new Reasoner() {
            public String ask(String system, String prompt) {
                return "LLM_UNAVAILABLE: test";
            }

            public boolean available() {
                return false;
            }
        };

        ResearchTools tools = mock(ResearchTools.class);

        when(tools.search(anyString()))
                .thenReturn("mock research result");

        ExecutionRepository repo =
                mock(ExecutionRepository.class);

        var agent = new AutonomousResearchAgent(
                reasoner,
                tools,
                repo,
                new SimpleMeterRegistry(),
                2
        );

        ResearchExecution execution =
                agent.run("Study battery recycling");

        assertNotNull(execution.id);
        assertTrue(execution.report.contains("LLM"));

        verify(repo, atLeastOnce()).save(any());
    }

    @Test
    void searchFailureIsRecordedAndExecutionRemainsIncomplete()
            throws Exception {

        Reasoner reasoner = new Reasoner() {
            public String ask(String system, String prompt) {
                return "LLM_UNAVAILABLE: test";
            }

            public boolean available() {
                return false;
            }
        };

        ResearchTools tools = mock(ResearchTools.class);

        when(tools.search(anyString()))
                .thenThrow(
                        new RuntimeException("Simulated search failure")
                );

        ExecutionRepository repo =
                mock(ExecutionRepository.class);

        var agent = new AutonomousResearchAgent(
                reasoner,
                tools,
                repo,
                new SimpleMeterRegistry(),
                3
        );

        ResearchExecution execution =
                agent.run("Research battery recycling");

        assertEquals("INCOMPLETE", execution.status);
        assertFalse(execution.successful);

        assertTrue(
                execution.errors.stream()
                        .anyMatch(error ->
                                error.contains("Web research failed"))
        );

        verify(tools, times(1)).search(anyString());
        verify(repo, atLeastOnce()).save(any());
    }

    @Test
    void calculatorFailureDoesNotProduceFalseCompletion()
            throws Exception {

        Reasoner reasoner = new Reasoner() {
            public String ask(String system, String prompt) {
                return "LLM_UNAVAILABLE: test";
            }

            public boolean available() {
                return false;
            }
        };

        ResearchTools tools = mock(ResearchTools.class);

        ExecutionRepository repo =
                mock(ExecutionRepository.class);

        var agent = new AutonomousResearchAgent(
                reasoner,
                tools,
                repo,
                new SimpleMeterRegistry(),
                3
        );

        ResearchExecution execution =
                agent.run("Calculate the result of 10 / 0");

        assertEquals("INCOMPLETE", execution.status);
        assertFalse(execution.successful);

        assertTrue(
                execution.errors.stream()
                        .anyMatch(error ->
                                error.contains("Calculator failed"))
        );

        verify(repo, atLeastOnce()).save(any());
    }

    @Test
    void recoversAfterTemporarySearchFailure()
            throws Exception {

        AtomicInteger aiCalls = new AtomicInteger();

        Reasoner reasoner = new Reasoner() {

            @Override
            public String ask(String system, String prompt) {

                int call = aiCalls.getAndIncrement();

                switch (call) {

                    case 0:
                        return "1. Search reliable sources\n"
                                + "2. Evaluate evidence\n"
                                + "3. Prepare report";

                    case 1:
                        return "TASK_TYPE: RESEARCH\n"
                                + "ACTION: SEARCH\n"
                                + "QUERY: battery recycling research";

                    case 2:
                        return "TASK_TYPE: RESEARCH\n"
                                + "ACTION: SEARCH\n"
                                + "QUERY: battery recycling environmental impact";

                    case 3:
                        return "TASK_TYPE: RESEARCH\n"
                                + "ACTION: COMPLETE";

                    case 4:
                        return "# Battery Recycling Research\n\n"
                                + "Battery recycling helps recover valuable "
                                + "materials and reduce environmental impacts. "
                                + "[Source 99]\n\n"
                                + "Unverified reference: "
                                + "https://example.com/unverified";

                    case 5:
                        return "Claim 1: SUPPORTED. "
                                + "The retrieved evidence discusses "
                                + "battery recycling and material recovery.";

                    default:
                        return "ACTION: COMPLETE";
                }
            }

            @Override
            public boolean available() {
                return true;
            }
        };

        ResearchTools tools = mock(ResearchTools.class);

        when(tools.search(anyString()))
                .thenThrow(
                        new RuntimeException("Simulated temporary failure")
                )
                .thenReturn(createSearchResults("recovery-a", 1))
                .thenReturn(createSearchResults("recovery-b", 6));

        ExecutionRepository repo =
                mock(ExecutionRepository.class);

        var agent = new AutonomousResearchAgent(
                reasoner,
                tools,
                repo,
                new SimpleMeterRegistry(),
                3
        );

        ResearchExecution execution =
                agent.run("Research battery recycling");

        // Execution and recovery checks
        assertEquals("COMPLETED", execution.status);
        assertTrue(execution.successful);
        assertEquals(3, execution.toolCalls);
        assertEquals(2, execution.successfulSearchCalls);

        assertTrue(
                execution.errors.stream()
                        .anyMatch(error ->
                                error.contains("Web research failed"))
        );

        assertTrue(
                execution.history.stream()
                        .anyMatch(event ->
                                event.contains("RECOVERY_CONTROLLER"))
        );

        assertTrue(
                execution.history.stream()
                        .anyMatch(event ->
                                event.contains("FINAL_COMPLETION_CHECK")
                                        && event.contains("successful=true"))
        );

        assertTrue(execution.replans > 0);

        // Citation validation checks
        assertTrue(
                execution.report.contains("Citation Validation Warnings"),
                "Expected citation validation warnings"
        );

        assertTrue(
                execution.report.contains("Source 99"),
                "Expected warning for unknown source number"
        );

        assertTrue(
                execution.report.contains("https://example.com/unverified"),
                "Expected warning for unverified URL"
        );

        verify(tools, times(3)).search(anyString());
        verify(repo, atLeastOnce()).save(any());
    }


	private static String createSearchResults(
	        String prefix,
	        int start) {
	
	    StringBuilder result = new StringBuilder();
	
	    result.append("Provider: Tavily Search API\n");
	    result.append("Query: battery recycling\n\n");
	
	    String[] topics = {
	            "Lithium-ion battery collection systems and recovery methods",
	            "Environmental benefits of recovering cobalt and nickel",
	            "Industrial battery recycling technologies and processes",
	            "Battery waste management policies and regulatory frameworks",
	            "Economic opportunities in second-life battery applications",
	            "Hydrometallurgical techniques for recycling battery materials",
	            "Environmental assessment of battery recycling facilities",
	            "Circular economy strategies for sustainable battery production",
	            "Safety practices for handling and processing battery waste",
	            "Emerging innovations in battery material recovery"
	    };
	
	    for (int i = start; i < start + 5; i++) {
	
	        result.append("SOURCE ")
	                .append(i - start + 1)
	                .append("\n");
	
	        result.append("Title: Battery Recycling Research ")
	                .append(i)
	                .append("\n");
	
	        result.append("Content: This research source examines ")
	                .append(topics[(i - 1) % topics.length])
	                .append(". It also discusses battery recycling processes, ")
	                .append("recovery of valuable materials, environmental ")
	                .append("impacts, and industrial recycling practices ")
	                .append("with detailed research findings.\n");
	
	        result.append("URL: https://example.com/")
	                .append(prefix)
	                .append("/source")
	                .append(i)
	                .append("\n\n");
	    }
	
	    return result.toString();
	}
}