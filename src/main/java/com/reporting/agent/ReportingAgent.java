// agent/ReportingAgent.java
package com.reporting.agent;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.reporting.agent.tools.DataAggregationTool;
import com.reporting.agent.tools.ReportGeneratorTool;
import com.reporting.agent.tools.TrendAnalysisTool;

import java.util.List;
import java.util.Map;
@Component
@Slf4j
public class ReportingAgent {
    
    private final ReportAssistant assistant;
    private final DataAggregationTool dataTool;
    private final TrendAnalysisTool trendTool;
    private final ReportGeneratorTool reportTool;
    
    public ReportingAgent(
            @Value("${openai.api-key}") String apiKey,
            DataAggregationTool dataTool,
            TrendAnalysisTool trendTool,
            ReportGeneratorTool reportTool) {
        
        this.dataTool = dataTool;
        this.trendTool = trendTool;
        this.reportTool = reportTool;
        
        OpenAiChatModel model = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gpt-4o")
                .temperature(0.3)
                .build();
        
        this.assistant = AiServices.builder(ReportAssistant.class)
                .chatLanguageModel(model)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(20))
                .tools(dataTool, trendTool, reportTool)
                .build();
    }
    
    public String generateReport(String reportType, Long projectId, Map<String, Object> parameters) {
        String prompt = buildPrompt(reportType, projectId, parameters);
        log.info("Generating report with prompt: {}", prompt);
        return assistant.processReportRequest(prompt);
    }
    
    public String analyzeData(String query) {
        return assistant.analyzeData(query);
    }
    
    private String buildPrompt(String reportType, Long projectId, Map<String, Object> params) {
        return String.format("""
            Generate a %s report for project ID: %s
            
            Requirements:
            1. Aggregate relevant data using available tools
            2. Analyze trends and patterns
            3. Identify key insights and risks
            4. Provide actionable recommendations
            5. Format the report professionally
            
            Additional parameters: %s
            """, reportType, projectId, params);
    }
    
    // Inner interface for AI Services
    interface ReportAssistant {
        @SystemMessage("""
            You are an AI reporting agent specialized in project and resource management.
            Your responsibilities:
            - Generate accurate, insightful reports
            - Analyze project metrics and resource utilization
            - Identify trends, risks, and opportunities
            - Provide actionable recommendations
            
            Always use the available tools to gather data before generating reports.
            Be concise but comprehensive. Use data to support all claims.
            """)
        String processReportRequest(@UserMessage String request);
        
        @SystemMessage("Analyze the provided data and extract meaningful insights.")
        String analyzeData(@UserMessage String query);
    }
}