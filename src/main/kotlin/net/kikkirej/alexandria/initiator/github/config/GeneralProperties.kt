package net.kikkirej.alexandria.initiator.github.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties("alexandria")
class GeneralProperties{
    var sharedfolder: String = "/alexandriadata"
    var camundaEndpoint: String = ""
    var processDefintionKey="alexandria-default"
}