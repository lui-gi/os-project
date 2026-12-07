import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// testing cv mode first, load config first though
public class Main 
{
	public static void main(String[] args) 
	{
		String mode = argument(args, "--mode");
		String configFile = argument(args, "--config");
		String outDir = argument(args, "--out");

		if (!mode.equals("cv") && !mode.equals("sem")) {
			
		}

		Config config = null;

		try () {} catch {}

		/* testing
		Config config = new Config();
		config.load("config/public.txt");
		*/
	}
}
