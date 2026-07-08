package at.mci.newsmap.importer.service.LLM;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class Request {
    private String agent_id;
    private int agent_version;
    private List<Input> inputs;

    public Request(String agentId, int agentVersion, String content) {
        this.agent_id = agentId;
        this.agent_version = agentVersion;
        this.inputs = List.of(new Input("user", content));
    }

    @Data
    @AllArgsConstructor
    public class Input {
        private String role;
        private String content;
    }
}
