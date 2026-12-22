package com.nexgile.factoryiq.controller;

import com.nexgile.factoryiq.dto.ApiResponse;
import com.nexgile.factoryiq.dto.PageResult;
import com.nexgile.factoryiq.entity.KnowledgeArticle;
import com.nexgile.factoryiq.exception.ApiException;
import com.nexgile.factoryiq.repository.KnowledgeArticleRepository;
import com.nexgile.factoryiq.security.AppUser;
import com.nexgile.factoryiq.service.CrudSupport;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/** Knowledge base. Articles marked INTERNAL are hidden from customer-side users. */
@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeArticleController extends CrudController<KnowledgeArticle> {

    public KnowledgeArticleController(KnowledgeArticleRepository repository, CrudSupport support) {
        super(repository, KnowledgeArticle.class, support);
    }

    @Override
    @GetMapping
    public ApiResponse<PageResult<KnowledgeArticle>> list(@RequestParam Map<String, String> params,
                                                          @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
                                                          @AuthenticationPrincipal AppUser user) {
        Map<String, String> p = new HashMap<>(params);
        if (user.external()) p.put("audience", "EXTERNAL");
        return super.list(p, pageable, user);
    }

    @Override
    @GetMapping("/{id}")
    public ApiResponse<KnowledgeArticle> get(@PathVariable Long id, @AuthenticationPrincipal AppUser user) {
        ApiResponse<KnowledgeArticle> r = super.get(id, user);
        if (user.external() && "INTERNAL".equals(r.data().getAudience())) throw ApiException.notFound("KnowledgeArticle");
        return r;
    }

    @Override
    protected boolean externalCanCreate() {
        return false;
    }

    @Override
    protected boolean externalCanUpdate() {
        return false;
    }
}
