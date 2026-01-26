package com.idrsys.ailis.req.application.required.external

import com.idrsys.ailis.req.application.dto.response.inner.BaseAttachedFileResponse
import com.idrsys.ailis.req.application.dto.response.inner.BaseDepartmentResponse
import com.idrsys.ailis.req.application.dto.response.inner.BaseSysCodeResponse
import com.idrsys.ailis.req.application.dto.response.inner.BaseUserAutoCompleteResponse
import com.idrsys.ailis.req.application.dto.response.inner.BaseUserResponse

interface BaseServicePort {
    suspend fun getUser(userId: String?): BaseUserResponse?
    suspend fun getUsers(): List<BaseUserResponse>?
    suspend fun getUsersByIds(userIds: List<String>): List<BaseUserResponse>?
    suspend fun getUserAutoCompleteList(creatorNm: String?): List<BaseUserAutoCompleteResponse>?
    suspend fun getDepartments(): List<BaseDepartmentResponse>?
    suspend fun findDepartmentById(departmentId: String?): BaseDepartmentResponse?
    suspend fun findDepartmentByDeptTypeCd(deptTypeCd: String?): BaseDepartmentResponse?
    suspend fun getDepartmentsByIds(deptCds: List<String>): List<BaseDepartmentResponse>?
    suspend fun getChildrenSystemCodes(cateCds: List<String>): Map<String, List<BaseSysCodeResponse>>?
    suspend fun getAttachedFile(attachedFileId: String): BaseAttachedFileResponse?
    suspend fun getAttachedFilesByIds(ids: List<String>): List<BaseAttachedFileResponse>?
    suspend fun getAttachedFilesByGroupId(groupId: String): List<BaseAttachedFileResponse>?
    suspend fun downloadFile(attachedFileId: String): ByteArray
    suspend fun logicallyDeleteAttachedFileGroup(groupId: String)
}
