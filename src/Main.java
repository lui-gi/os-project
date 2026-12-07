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
			exit(1, "--mode MUST be either 'cv' or 'sem'");	
		}

		Config config = null;

		try {
			config = Config.load(configFile);
		} catch (IOException | IllegalArgumentException e) {
			exit(1, "error lolz, the error file is: " + configFile + " and the error was " + e);
		}


		/* testing
		Config config = new Config();
		config.load("config/public.txt");
		*/
	}
}
