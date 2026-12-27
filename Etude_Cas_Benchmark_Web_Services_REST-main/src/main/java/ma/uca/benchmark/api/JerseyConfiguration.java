package ma.uca.benchmark.api;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
@Component @Configuration @Profile("jersey")
public class JerseyConfiguration extends ResourceConfig {
    public JerseyConfiguration() { packages("ma.uca.benchmark.api"); }
}
