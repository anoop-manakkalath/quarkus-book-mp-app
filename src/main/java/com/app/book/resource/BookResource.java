package com.app.book.resource;

import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import com.app.book.entity.BookEntity;
import com.app.book.mapper.BookMapper;
import com.app.book.model.Book;

import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.jbosslog.JBossLog;

@ApplicationScoped
@Path("/books")
@DeclareRoles({"admin", "user"})
@JBossLog
public class BookResource {

    private final BookMapper mapper;

    @Inject
    public BookResource(BookMapper mapper) {
        this.mapper = mapper;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"admin", "user"})
    public Response searchBooks(@QueryParam("title") String title, @QueryParam("author") String author) {
    	var books = BookEntity.searchBook(title, author)
                .stream()
                .map(mapper::toDto)
                .toList();

    	log.infof("Fetched %d books for search criteria.", books.size());
        return Response.ok(books).build();
	}
    
	@GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
	@RolesAllowed({"admin", "user"})
    public Response getById(@PathParam("id") long id) {
        var bookEntity = BookEntity.findBookById(id);
        if (Objects.nonNull(bookEntity)) {
            log.infof("The book with id '%d' fetched.", id);
            return Response.ok(mapper.toDto(bookEntity)).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity(bookNotFound(id))
                       .build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"admin"})
    @Transactional
    public Response create(Book book) {
        if (StringUtils.isBlank(book.getTitle())) {
            return Response.status(Response.Status.BAD_REQUEST).entity(invalidBook()).build();
        }
        var bookEntity = mapper.toEntity(book);
        bookEntity.persist();
        var savedBook = mapper.toDto(bookEntity);
        log.infof("The book '%s' saved.", savedBook.getTitle());
        return Response.status(Response.Status.CREATED).entity(savedBook).build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"admin"})
    @Transactional
    public Response update(@PathParam("id") long id, Book book) {
        if (StringUtils.isBlank(book.getTitle())) {
            return Response.status(Response.Status.BAD_REQUEST).entity(invalidBook()).build();
        }
        var existingEntity = BookEntity.findBookById(id);
        if (existingEntity != null) {
            existingEntity.title = book.getTitle();
            existingEntity.author = book.getAuthor();
            var updatedBook = mapper.toDto(existingEntity);
            log.infof("The book '%s' updated.", updatedBook.getTitle());
            return Response.ok(updatedBook).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity(bookNotFound(id))
                       .build();
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"admin"})
    @Transactional
    public Response delete(@PathParam("id") long id) {
        BookEntity existingEntity = BookEntity.findById(id);
        if (existingEntity != null) {
            existingEntity.delete();
            log.infof("The book with id '%d' deleted.", id);
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity(bookNotFound(id))
                       .build();
    }
        
    private String invalidBook() {
        log.error("Title must not be empty");
        return """
                {
                    "error": "Title must not be empty"
                }
                """;
    }
    
    private String bookNotFound(long id) {
        log.errorf("The book with id '%d' not found.", id);
        return """
                {
                    "error": "The book with id '%d' not found"
                }
                """.formatted(id);
    }
}
