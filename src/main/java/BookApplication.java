import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;
import lombok.extern.jbosslog.JBossLog;

@QuarkusMain
@JBossLog
public class BookApplication {
	
	void main(String... args) {
        if (System.getProperty("quarkus.profile") == null && System.getenv("QUARKUS_PROFILE") == null) {
            System.setProperty("quarkus.profile", "dev");
        }
        
        Quarkus.run(args);
        log.info("[ OK ] Book Service is running. Access endpoints at /api");
    }
}
