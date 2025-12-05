package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.linkinfo.LinkInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.linkinfo.LinkInfoListResponse
import com.idrsys.ailis.req.application.usecase.LinkInfoUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class LinkInfoService(
    // TODO: Inject LinkInfoCustomRepository when created
    // TODO: Inject LinkInfoMapper when created
) : LinkInfoUseCase {
    override suspend fun getLinkInfoPage(searchParam: LinkInfoSearchParam, pageable: Pageable): Page<LinkInfoListResponse> {
        // TODO: Implement after creating LinkInfoCustomRepository and LinkInfoMapper
        return PageImpl(emptyList(), pageable, 0)
    }
}
