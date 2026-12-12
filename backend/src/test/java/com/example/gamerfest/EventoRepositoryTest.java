package com.example.gamerfest;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class EventoRepositoryTest {

    @Test
    @SuppressWarnings("unchecked")
    void deberiaFiltrarEventosPorNombreNormalizado() {
        Root<Evento> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<String> nombre = mock(Path.class);
        Expression<String> nombreNormalizado = mock(Expression.class);
        Predicate filtro = mock(Predicate.class);
        Predicate resultadoEsperado = mock(Predicate.class);

        when(root.<String>get("nombre")).thenReturn(nombre);
        when(cb.lower(nombre)).thenReturn(nombreNormalizado);
        when(cb.like(nombreNormalizado, "%gamerfest%"))
                .thenReturn(filtro);
        when(cb.and(new Predicate[]{filtro}))
                .thenReturn(resultadoEsperado);

        var specification = EventoRepository.conFiltros(
                " GamerFest ", null, null, null, null, null, null);

        Predicate resultado = specification.toPredicate(root, query, cb);

        assertSame(resultadoEsperado, resultado);
        verify(cb).like(nombreNormalizado, "%gamerfest%");
    }


    @Test
    @SuppressWarnings("unchecked")
    void deberiaIgnorarFiltrosNulosYVacios() {
        Root<Evento> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Predicate esperado = mock(Predicate.class);

        when(cb.and(new Predicate[0])).thenReturn(esperado);

        var sinFiltros = EventoRepository.conFiltros(
                null, null, null, null, null, null, null);

        var filtrosVacios = EventoRepository.conFiltros(
                " ", "", " ", "", " ", null, null);

        assertSame(esperado, sinFiltros.toPredicate(root, query, cb));
        assertSame(esperado, filtrosVacios.toPredicate(root, query, cb));

        verify(cb, times(2)).and(new Predicate[0]);
        verifyNoInteractions(root);
    }

    @Test
    @SuppressWarnings("unchecked")
    void deberiaCombinarTodosLosFiltrosNormalizados() {
        Root<Evento> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        String[] campos = {
                "nombre", "videojuego", "categoria", "pais", "ciudad"
        };
        String[] valores = {
                "%festival%", "%minecraft%", "torneo", "%chile%", "%santiago%"
        };

        Predicate[] filtros = new Predicate[7];

        for (int i = 0; i < campos.length; i++) {
            Path<String> campo = mock(Path.class);
            Expression<String> normalizado = mock(Expression.class);
            filtros[i] = mock(Predicate.class);

            when(root.<String>get(campos[i])).thenReturn(campo);
            when(cb.lower(campo)).thenReturn(normalizado);

            if (i == 2) {
                when(cb.equal(normalizado, valores[i]))
                        .thenReturn(filtros[i]);
            } else {
                when(cb.like(normalizado, valores[i]))
                        .thenReturn(filtros[i]);
            }
        }

        var fecha = java.time.LocalDate.of(2026, 12, 20);
        Path<java.time.LocalDate> campoFecha = mock(Path.class);
        Path<Modalidad> campoModalidad = mock(Path.class);

        filtros[5] = mock(Predicate.class);
        filtros[6] = mock(Predicate.class);

        when(root.<java.time.LocalDate>get("fecha"))
                .thenReturn(campoFecha);
        when(root.<Modalidad>get("modalidad"))
                .thenReturn(campoModalidad);

        when(cb.equal(campoFecha, fecha)).thenReturn(filtros[5]);
        when(cb.equal(campoModalidad, Modalidad.PRESENCIAL))
                .thenReturn(filtros[6]);

        Predicate esperado = mock(Predicate.class);
        when(cb.and(filtros)).thenReturn(esperado);

        var specification = EventoRepository.conFiltros(
                " Festival ", " Minecraft ", " TORNEO ",
                " Chile ", " Santiago ", fecha, Modalidad.PRESENCIAL);

        assertSame(esperado, specification.toPredicate(root, query, cb));
        verify(cb).and(filtros);
    }

}