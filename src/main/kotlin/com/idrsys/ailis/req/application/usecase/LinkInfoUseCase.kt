package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.linkinfo.LinkInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.linkinfo.LinkInfoListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface LinkInfoUseCase {
    suspend fun getLinkInfoPage(searchParam: LinkInfoSearchParam, pageable: Pageable): Page<LinkInfoListResponse>
}
