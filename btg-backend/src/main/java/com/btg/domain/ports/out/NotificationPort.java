package com.btg.domain.ports.out;

import com.btg.domain.model.Client;

public interface NotificationPort {
    void sendNotification(Client client, String message);
}
