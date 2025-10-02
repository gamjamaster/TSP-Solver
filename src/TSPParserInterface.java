import java.io.IOException;

public interface TSPParserInterface {
     
    double[][] parse(String filename) throws IOException;
    

    int getDimension();
}