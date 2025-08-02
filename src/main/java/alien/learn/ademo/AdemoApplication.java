package alien.learn.ademo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("alien.learn.ademo.mapper")
public class AdemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(AdemoApplication.class, args);
	}

}