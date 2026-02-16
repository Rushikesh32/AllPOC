package org.javaproject.AKV;

import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.SecretClientBuilder;

public class AzureKeyVault {
    private final SecretClient secretClient;

    public AzureKeyVault(){
        String keyVaultUrl = "https://<key-vault-name>.vault.azure.net/";
        this.secretClient = new SecretClientBuilder()
                .vaultUrl(keyVaultUrl)
                .credential(new DefaultAzureCredentialBuilder().build())
                .buildClient();
    }
    public String getSecrete(String secreteName){
        return secretClient.getSecret(secreteName).getValue();
    }
    public void Main() throws Exception {
       String pass = getSecrete("MyPassword");
    }

}
