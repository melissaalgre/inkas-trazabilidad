package pe.inkasberries.trazabilidad.security;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import pe.inkasberries.trazabilidad.model.RolUsuario;

import java.util.Map;
import java.util.Set;

import static pe.inkasberries.trazabilidad.security.Permiso.*;

/**
 * Matriz rol → permisos. La autorización se valida en el SERVIDOR (RNF-03);
 * la interfaz solo oculta opciones para mejorar la experiencia.
 */
public final class PoliticaAcceso {

    private static final Map<RolUsuario, Set<Permiso>> MATRIZ = ImmutableMap.<RolUsuario, Set<Permiso>>builder()
            .put(RolUsuario.ADMINISTRADOR, Sets.immutableEnumSet(VER_DASHBOARD, VER_LOTES, GESTIONAR_LOTES,
                    VER_COSECHA, REGISTRAR_COSECHA, EXPORTAR_REPORTES, VER_AUDITORIA, VER_PROCESO,
                    REGISTRAR_RECEPCION, REGISTRAR_CALIDAD, REGISTRAR_PACKING, VER_TRAZABILIDAD, VER_MONITOREO))
            .put(RolUsuario.SUPERVISOR, Sets.immutableEnumSet(VER_DASHBOARD, VER_LOTES, VER_COSECHA,
                    EXPORTAR_REPORTES, VER_PROCESO, VER_TRAZABILIDAD))
            .put(RolUsuario.COSECHA, Sets.immutableEnumSet(VER_DASHBOARD, VER_LOTES, GESTIONAR_LOTES,
                    VER_COSECHA, REGISTRAR_COSECHA, VER_TRAZABILIDAD))
            .put(RolUsuario.RECEPCION, Sets.immutableEnumSet(VER_DASHBOARD, VER_LOTES, VER_COSECHA,
                    VER_PROCESO, REGISTRAR_RECEPCION, VER_TRAZABILIDAD))
            .put(RolUsuario.CALIDAD, Sets.immutableEnumSet(VER_DASHBOARD, VER_LOTES, VER_PROCESO,
                    REGISTRAR_CALIDAD, VER_TRAZABILIDAD))
            .put(RolUsuario.PACKING, Sets.immutableEnumSet(VER_DASHBOARD, VER_LOTES, VER_PROCESO,
                    REGISTRAR_PACKING, VER_TRAZABILIDAD))
            .build();

    private PoliticaAcceso() {
    }

    public static boolean permite(RolUsuario rol, Permiso permiso) {
        return rol != null && MATRIZ.getOrDefault(rol, Set.of()).contains(permiso);
    }

    public static Set<Permiso> permisosDe(RolUsuario rol) {
        return rol == null ? Set.of() : MATRIZ.getOrDefault(rol, Set.of());
    }
}
