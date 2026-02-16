package org.javaproject.sftp;

import org.apache.sshd.common.file.root.RootedFileSystemProvider;
import org.apache.sshd.common.session.Session;
import org.apache.sshd.common.session.SessionListener;
import org.apache.sshd.server.SshServer;
import org.apache.sshd.server.keyprovider.SimpleGeneratorHostKeyProvider;
import org.apache.sshd.server.subsystem.sftp.SftpSubsystemFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class CreateSftpServer {
    public static void main(String[] args) throws IOException {
        SshServer sshd = SshServer.setUpDefaultServer();
        sshd.setHost("localhost");
        sshd.setPort(2222);
        sshd.setKeyPairProvider(new SimpleGeneratorHostKeyProvider(Files.createTempFile("hostkey",".ser")));

        sshd.setPasswordAuthenticator((username,password,session) ->"demo".equals(username) && "test".equals(password));

//        Path virtualRoot = Files.createTempDirectory("sftp-server");
//        System.out.println("virtual root directory created at:"+ virtualRoot.toAbsolutePath());
//
//        Path subDir = Files.createDirectory(virtualRoot.resolve("subdir"));
//        Files.createFile(subDir.resolve("teatfile.txt"));
//
//        sshd.setFileSystemFactory(new VirtualFileSystemFactory(virtualRoot.toAbsolutePath()));
        sshd.setSubsystemFactories(Collections.singletonList(new SftpSubsystemFactory()));

        Path virtualRoot = Files.createTempDirectory("sftp-server");

        // Step 2: Define dynamic folder structure
        List<String> dynamicFolders = List.of(
                "user1/docs/reports",
                "user1/images",
                "user2/projects/code",
                "user2/projects/design",
                "shared/data/2024",
                "shared/logs"
        );

        // Step 3: Create the folders dynamically
        createDynamicFolders(virtualRoot, dynamicFolders);


        sshd.setFileSystemFactory(session -> {
            // Return a new file system rooted at the temporary directory
            return new RootedFileSystemProvider().newFileSystem(virtualRoot, Collections.emptyMap());
        });

        CountDownLatch latch = new CountDownLatch(1);
        sshd.addSessionListener(new SessionListener() {
            @Override
            public void sessionClosed(Session session) {
                System.out.println("Session closed"+ session);
                try{
                    Files.walk(virtualRoot)
                            .sorted((a,b)->b.compareTo(a))
                            .forEach(path->{
                                try{
                                    Files.delete(path);
                                } catch (IOException e) {
                                    System.err.println("failed to delete"+path+":"+e.getMessage());
                                }
                            });
                    System.out.println("virtual root directory deleted :"+ virtualRoot.toAbsolutePath());
                } catch (Exception e) {
                    System.err.println("failed to delete virtual root directory:"+e.getMessage());
                }
                latch.countDown();
            }
        });

        try{
            sshd.start();
            System.out.println("Sftp server is started at the port 2222");
            latch.await();
            sshd.stop();
            System.out.println("sftp server stoped");
        } catch (Exception e) {
            System.out.println("error{}"+ e);
        }
    }

    // Method to create folders dynamically
    private static void createDynamicFolders(Path baseDir, List<String> folders) {
        try {
            for (String folder : folders) {
                Path folderPath = baseDir.resolve(folder); // Resolve relative to base directory
                Files.createDirectories(folderPath); // Create the directories
                System.out.println("Created folder: " + folderPath.toAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Error creating directories: " + e.getMessage());
        }
    }
}
