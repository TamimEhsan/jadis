package jadis;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Config {

    private static class ConfigValue {
        String domain;
        String value;
        public ConfigValue(String _domain, String _value) {
            domain = _domain;
            value = _value;
        }
    }

    private static Map<String,ConfigValue> configMap;
    public static Config INSTANT = new Config();

    private Config() {
        configMap = new HashMap<>();
        populateDefaults();
    }

    private void populateDefaults() {
        configMap.put("tcp_port",new ConfigValue("Server", "6379"));
        configMap.put("role",new ConfigValue("Replication", "master"));

    }

    public void init() {}

    public String getValue(String key) {
        ConfigValue configValue = configMap.get(key);
        return configValue.value;
    }

    public ConfigValue getConfigValue(String key) {
        return configMap.get(key);
    }

    public void setValue(String key, String value) {
        ConfigValue configValue = configMap.get(key);
        if ( configValue == null ) return;
        configValue.value = value;
    }

    public Set<String> getDomains() {
        return configMap.values().stream().map(e -> e.domain).collect(Collectors.toSet());
    }

    public String getValues(String domain) {
        return configMap.entrySet().stream().filter( entry -> entry.getValue().domain.equalsIgnoreCase(domain))
                .map(e -> e.getKey()+":"+e.getValue().value+"\n")
                .collect(Collectors.joining());
    }

}
