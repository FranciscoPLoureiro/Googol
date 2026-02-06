package googol;

import java.rmi.*;
import java.rmi.server.*;
import java.rmi.registry.*;
import java.util.concurrent.*;
import java.io.*;
import java.util.*;

/**
 * Interface DownloaderInterface que define os métodos remotos para o downloader.
 * Esta interface é utilizada para comunicação entre o downloader e a gateway, 
 * utilizando RMI (Remote Method Invocation).
 */
public interface DownloaderInterface extends Remote{
        
}
