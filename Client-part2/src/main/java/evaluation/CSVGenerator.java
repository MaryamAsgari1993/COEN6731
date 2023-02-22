package evaluation;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;


public class CSVGenerator {

  public void writeFile(String filename, String filepath, List<Future<List<ResultInfo>>> content)
      throws IOException, ExecutionException, InterruptedException {
    FileWriter fileWriter = new FileWriter(String.valueOf(Paths.get(filepath, filename)));
    fileWriter.write("\"Start Time\",\"Request Type\",\"Latency\",\"Response Code\"\n");
    for (Future<List<ResultInfo>> list : content) {
      for (ResultInfo requestResult : list.get()) {
        fileWriter.write(requestResult.toString());
      }
    }
    fileWriter.close();
  }
}
