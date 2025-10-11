package jadis;

import java.util.HashMap;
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
        configMap.put("master_replid",new ConfigValue("Replication", Util.generateRandomAlphaNumericId(40)));
        configMap.put("master_repl_offset",new ConfigValue("Replication", "0"));
        configMap.put("master_host",new ConfigValue("Replication", ""));
        configMap.put("master_port",new ConfigValue("Replication", ""));

        configMap.put("slave_repl_offset",new ConfigValue("Replication", "0"));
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
                .map(e -> e.getKey()+":"+e.getValue().value+"\r\n")
                .collect(Collectors.joining());
    }

}
