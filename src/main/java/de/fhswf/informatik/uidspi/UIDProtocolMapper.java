package de.fhswf.informatik.uidspi;

import org.keycloak.models.*;
import org.keycloak.protocol.oidc.mappers.AbstractOIDCProtocolMapper;
import org.keycloak.protocol.oidc.mappers.OIDCAccessTokenMapper;
import org.keycloak.protocol.oidc.mappers.OIDCAttributeMapperHelper;
import org.keycloak.provider.ProviderConfigProperty;
import org.keycloak.representations.IDToken;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static java.util.Objects.requireNonNull;

@SuppressWarnings("unused")
public final class UIDProtocolMapper extends AbstractOIDCProtocolMapper implements OIDCAccessTokenMapper {
    private static final String keyBase = "de.fh-swf.uidspi.";
    private static final String keyNextUIDStorage = keyBase + "nextUID";
    private static final String keyAssignedUID    = keyBase + "linuxUID";
    private static final long startingUID = 100_000L;
    private static final Object uidMutex = new Object();
    private static final List<ProviderConfigProperty> providerConfig = new ArrayList<>();

    static {
        OIDCAttributeMapperHelper.addTokenClaimNameConfig(providerConfig);
        OIDCAttributeMapperHelper.addIncludeInTokensConfig(providerConfig, UIDProtocolMapper.class);
    }

    private static long assignNewUID(final RealmModel realm) {
        synchronized (uidMutex) {
            final long uid = realm.getAttribute(keyNextUIDStorage, startingUID);
            realm.setAttribute(keyNextUIDStorage, uid + 1L);
            return uid;
        }
    }

    @Override protected void setClaim(
            final IDToken token,
            final ProtocolMapperModel mappingModel,
            final UserSessionModel userSession,
            final KeycloakSession keycloakSession,
            final ClientSessionContext clientSessionCtx
    ) {
        requireNonNull(token);
        requireNonNull(mappingModel);
        requireNonNull(userSession);
        requireNonNull(keycloakSession);
        requireNonNull(clientSessionCtx);
        final UserModel user = userSession.getUser();
        requireNonNull(user);
        super.setClaim(token, mappingModel, userSession, keycloakSession, clientSessionCtx);

        final String assignedUIDConf = user.getFirstAttribute(keyAssignedUID);
        final long assignedUID = assignedUIDConf == null ? assignNewUID(userSession.getRealm()) : Long.parseUnsignedLong(assignedUIDConf, 10);

        if (assignedUIDConf == null) {
            user.setSingleAttribute(keyAssignedUID, Long.toUnsignedString(assignedUID, 10));
        }

        OIDCAttributeMapperHelper.mapClaim(token, mappingModel, assignedUID);
    }

    @Override public String getDisplayCategory() {
        return TOKEN_MAPPER_CATEGORY;
    }

    @Override public String getDisplayType() {
        return "Assigns and persists unique Linux UIDs on user's first appearance.";
    }

    @Override public String getHelpText() {
        return "Custom ProtocolMapper for adding UID attributes to users when needed.";
    }

    @Override public List<ProviderConfigProperty> getConfigProperties() {
        return Collections.unmodifiableList(providerConfig);
    }

    @Override public String getId() {
        return "fhswf-uidspi";
    }
}
