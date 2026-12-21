package net.kikkirej.alexandria.initiator.github.camunda

import net.kikkirej.alexandria.initiator.github.config.GeneralProperties
import net.kikkirej.alexandria.initiator.github.db.Analysis
import net.kikkirej.alexandria.initiator.github.db.Project
import net.kikkirej.alexandria.initiator.github.db.Version
import org.springframework.http.MediaType
import org.springframework.web.client.RestClient
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class CamundaLayer (@Autowired val generalProperties: GeneralProperties, restClientBuilder: RestClient.Builder) {
    private val restClient: RestClient = restClientBuilder.build()

    fun startProcess(project: Project, version: Version, analysis: Analysis, filePath: String) {
        val processVariables = mutableMapOf<String, String>(
            "project_identifier" to project.externalIdentifier,
            "version_name" to version.name,
            "source_type" to project.source.type,
            "source_name" to project.source.name,
            "path" to filePath)
        addProjectVariables(project, processVariables)
        addVersionVariables(version, processVariables)
        startProcessInstance(generalProperties.processDefintionKey, analysis.id.toString(), processVariables.toMap())
    }

    private fun addProjectVariables(project: Project, processVariables: MutableMap<String, String>) {
        for(data in project.metadata){
            processVariables["project_"+data.key] = data.value
        }
    }

    private fun addVersionVariables(version: Version, processVariables: MutableMap<String, String>) {
        for(data in version.metadata){
            processVariables["version_"+data.key] = data.value.toString()
        }
    }

    /** Starts a process instance via the engine REST API (POST /process-definition/key/{key}/start). */
    private fun startProcessInstance(processDefinitionKey: String, businessKey: String, variables: Map<String, String>) {
        val body = mapOf(
            "businessKey" to businessKey,
            "variables" to variables.mapValues { mapOf("value" to it.value, "type" to "String") })
        restClient.post()
            .uri(generalProperties.camundaEndpoint.trimEnd('/') + "/process-definition/key/{key}/start", processDefinitionKey)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .retrieve()
            .toBodilessEntity()
    }
}
