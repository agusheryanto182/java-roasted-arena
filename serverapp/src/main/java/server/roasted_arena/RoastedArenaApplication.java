package server.roasted_arena;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RoastedArenaApplication implements CommandLineRunner {
	@Value("${spring.application.name}")
	private String appName;

	@Value("${server.port}")
	private int serverPort;

	public static void main(String[] args) {
		SpringApplication.run(RoastedArenaApplication.class, args);
	}

	@Override
	public void run(String... args) {
		System.out.printf("%s Running on http://localhost:%d/api ", appName, serverPort);
	}
}
